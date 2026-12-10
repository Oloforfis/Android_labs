package com.labs.domain

data class Employee(
    val id: String,
    val name: String,
    val position: String,
    val departmentId: String?
)

data class Department(
    val id: String,
    val name: String,
    val parentDepartmentId: String?
)