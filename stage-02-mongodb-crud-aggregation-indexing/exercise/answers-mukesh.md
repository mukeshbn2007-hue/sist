# Stage 2 · MongoDB Practice Exercise Answers

**Database:** `approval_workflow`  
**Reset command:** `mongosh scripts/00-reset-data.js`

---

## Part A · CRUD

### E1. List all of Karthik's requests, newest first (`requestNo` and `status` only, without `_id`)

```javascript
const karthik = db.users.findOne({ email: "karthik@approvalflow.test" });

db.requests.find(
  { "createdBy.userId": karthik._id },
  { _id: 0, requestNo: 1, status: 1 }
).sort({ createdAt: -1 });
```

### E2. Count PENDING requests assigned to Meena

```javascript
const meena = db.users.findOne({ email: "meena.reviewer@approvalflow.test" });

db.requests.countDocuments({
  "assignedReviewer.userId": meena._id,
  status: "PENDING"
});
```

### E3. Find requests whose decision was made by an ADMIN (`requestNo` and `decision.reason`)

```javascript
db.requests.find(
  { "decision.by.role": "ADMIN" },
  { _id: 0, requestNo: 1, "decision.reason": 1 }
);
```

### E4. Find requests that were escalated at some point and are now CLOSED

```javascript
db.requests.find(
  { escalatedAt: { $ne: null }, status: "CLOSED" },
  { _id: 0, requestNo: 1, status: 1, escalatedAt: 1, closedAt: 1 }
);
```

### E5. Page 2 (size 4) of all non-deleted requests, sorted by `createdAt` descending, plus `totalPages`

```javascript
const pageSize = 4;
const page = 2;

const total = db.requests.countDocuments({ deleted: false });
const totalPages = Math.ceil(total / pageSize);
print("totalPages:", totalPages);

db.requests.find(
  { deleted: false },
  { _id: 0, requestNo: 1, title: 1, status: 1, createdAt: 1 }
).sort({ createdAt: -1 }).skip((page - 1) * pageSize).limit(pageSize);
```

### E6. Guarded update on Divya's DRAFT (`REQ-2026-000010`) vs PENDING (`REQ-2026-000009`)

```javascript
const divya = db.users.findOne({ email: "divya@approvalflow.test" });

// 1) Guarded update on DRAFT (REQ-2026-000010) -> matchedCount: 1
const resDraft = db.requests.updateOne(
  {
    requestNo: "REQ-2026-000010",
    "createdBy.userId": divya._id,
    status: "DRAFT",
    deleted: false
  },
  {
    $set: { title: "Updated Draft Title" },
    $inc: { version: 1 },
    $currentDate: { updatedAt: true }
  }
);
print("DRAFT matchedCount:", resDraft.matchedCount); // 1

// 2) Same guarded update on PENDING (REQ-2026-000009) -> matchedCount: 0
const resPending = db.requests.updateOne(
  {
    requestNo: "REQ-2026-000009",
    "createdBy.userId": divya._id,
    status: "DRAFT",
    deleted: false
  },
  {
    $set: { title: "Updated Pending Title" },
    $inc: { version: 1 },
    $currentDate: { updatedAt: true }
  }
);
print("PENDING matchedCount:", resPending.matchedCount); // 0
// HTTP error the API would return: 409 Conflict (invalid state transition / not in DRAFT)
```

### E7. ADMIN deactivates Karthik with `findOneAndUpdate` and inserts `USER_STATUS_CHANGED` audit entry

```javascript
const admin = db.users.findOne({ role: "ADMIN" });

const oldKarthik = db.users.findOneAndUpdate(
  { email: "karthik@approvalflow.test" },
  { $set: { active: false }, $currentDate: { updatedAt: true } },
  { returnDocument: "before" }
);

db.audit_logs.insertOne({
  action: "USER_STATUS_CHANGED",
  actor: {
    userId: admin._id,
    email: admin.email,
    role: admin.role
  },
  entityType: "USER",
  entityId: oldKarthik._id.toString(),
  details: {
    before: { active: oldKarthik.active },
    after: { active: false }
  },
  at: new Date()
});
```

---

## Part B · Aggregation

### E8. Per category: total requests, approved, and rejected (sorted by total desc)

```javascript
db.requests.aggregate([
  {
    $group: {
      _id: "$category",
      total: { $sum: 1 },
      approved: {
        $sum: { $cond: [{ $eq: ["$decision.outcome", "APPROVED"] }, 1, 0] }
      },
      rejected: {
        $sum: { $cond: [{ $eq: ["$decision.outcome", "REJECTED"] }, 1, 0] }
      }
    }
  },
  { $sort: { total: -1 } }
]);
```

### E9. Per USER: total requests, real active (`PENDING` + `ESCALATED`), and stored `activeRequestCount`

```javascript
db.users.aggregate([
  { $match: { role: "USER" } },
  {
    $lookup: {
      from: "requests",
      localField: "_id",
      foreignField: "createdBy.userId",
      as: "reqs"
    }
  },
  {
    $project: {
      _id: 0,
      name: 1,
      email: 1,
      totalRequests: { $size: "$reqs" },
      realActiveCount: {
        $size: {
          $filter: {
            input: "$reqs",
            as: "r",
            cond: { $in: ["$$r.status", ["PENDING", "ESCALATED"]] }
          }
        }
      },
      storedActiveRequestCount: "$activeRequestCount"
    }
  }
]);
// Note: These two should never differ in production if counter updates are atomic/transactional.
```

### E10. Average hours between `createdAt` and `submittedAt` per priority (rounded to 1 decimal place)

```javascript
db.requests.aggregate([
  { $match: { submittedAt: { $ne: null } } },
  {
    $project: {
      priority: 1,
      hoursToSubmit: {
        $divide: [{ $subtract: ["$submittedAt", "$createdAt"] }, 1000 * 60 * 60]
      }
    }
  },
  {
    $group: {
      _id: "$priority",
      avgHours: { $avg: "$hoursToSubmit" }
    }
  },
  {
    $project: {
      _id: 0,
      priority: "$_id",
      avgHours: { $round: ["$avgHours", 1] }
    }
  }
]);
```

### E11. Top 3 users by number of actions in `audit_logs` in November 2026, with distinct actions

```javascript
db.audit_logs.aggregate([
  {
    $match: {
      at: {
        $gte: ISODate("2026-11-01T00:00:00Z"),
        $lt: ISODate("2026-12-01T00:00:00Z")
      },
      "actor.userId": { $ne: null }
    }
  },
  {
    $group: {
      _id: "$actor.userId",
      email: { $first: "$actor.email" },
      actionCount: { $sum: 1 },
      distinctActions: { $addToSet: "$action" }
    }
  },
  { $sort: { actionCount: -1 } },
  { $limit: 3 }
]);
```

### E12. Percentage of submitted requests that breached SLA, per priority (`CRITICAL`, `HIGH`, `MEDIUM`, `LOW`)

```javascript
db.requests.aggregate([
  { $match: { submittedAt: { $ne: null } } },
  {
    $group: {
      _id: "$priority",
      submitted: { $sum: 1 },
      breached: { $sum: { $cond: ["$sla.breached", 1, 0] } }
    }
  },
  {
    $project: {
      _id: 0,
      priority: "$_id",
      breachPct: {
        $round: [{ $multiply: [{ $divide: ["$breached", "$submitted"] }, 100] }, 1]
      },
      sortOrder: {
        $switch: {
          branches: [
            { case: { $eq: ["$_id", "CRITICAL"] }, then: 1 },
            { case: { $eq: ["$_id", "HIGH"] }, then: 2 },
            { case: { $eq: ["$_id", "MEDIUM"] }, then: 3 },
            { case: { $eq: ["$_id", "LOW"] }, then: 4 }
          ],
          default: 5
        }
      }
    }
  },
  { $sort: { sortOrder: 1 } },
  { $project: { sortOrder: 0 } }
]);
```

---

## Part C · Indexing (`requests_perf`)

### E13. Optimal index for `status: "PENDING"`, `priority: { $in: ["HIGH", "CRITICAL"] }`, `sort({ createdAt: -1 })`, `limit(20)`

Using the **ESR (Equality, Sort, Range)** rule: `status` (Equality) -> `createdAt` (Sort) -> `priority` (Range).

```javascript
db.requests_perf.dropIndexes();

db.requests_perf.createIndex({ status: 1, createdAt: -1, priority: 1 });

db.requests_perf.find({
  status: "PENDING",
  priority: { $in: ["HIGH", "CRITICAL"] }
}).sort({ createdAt: -1 }).limit(20).explain("executionStats");
// Execution plan uses IXSCAN with no blocking SORT stage and ~20 totalDocsExamined.
```

### E14. Covered query (`totalDocsExamined: 0`)

Include all queried and projected fields in the index and exclude `_id` in the projection:

```javascript
db.requests_perf.createIndex({
  "assignedReviewer.userId": 1,
  status: 1,
  requestNo: 1,
  "sla.dueAt": 1
});

db.requests_perf.find(
  { "assignedReviewer.userId": ObjectId("6744b0a1f1a2b3c4d5e6f002"), status: "PENDING" },
  { _id: 0, requestNo: 1, "sla.dueAt": 1 }
).explain("executionStats");
// PROJECTION_COVERED -> totalDocsExamined: 0
```
