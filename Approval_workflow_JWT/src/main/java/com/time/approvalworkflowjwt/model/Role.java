package com.time.approvalworkflowjwt.model;

/**
 * USER makes requests, APPROVER decides them, ADMIN can decide any request.
 */
public enum Role {
    USER, APPROVER, ADMIN
}
