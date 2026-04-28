package com.user.management.model;

/**
 * Application roles.
 *
 * ADMIN  – full system access (manage users, view everything)
 * OWNER  – PG owner access (manage rooms, tenants, expenses, reports)
 * TENANT – limited read/self-service access (own profile, own payments)
 */
public enum Role {
    ADMIN,
    OWNER,
    TENANT
}
