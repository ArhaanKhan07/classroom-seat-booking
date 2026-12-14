package com.classroom.booking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * Entity representing a student who books a classroom seat.
 */
@Entity
@Table(
    name = "STUDENT",
    indexes = {
        @Index(name = "idx_student_usn", columnList = "usn", unique = true),
        @Index(name = "idx_student_name", columnList = "full_name")
    }
)
public class Student extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "usn", nullable = false, unique = true, length = 20)
    private String usn;

    @Column(name = "department", nullable = false, length = 80)
    private String department;

    @Column(name = "semester", nullable = false)
    private Integer semester;

    public Student() {
    }

    public Student(String fullName, String usn, String department, Integer semester) {
        this.fullName = fullName;
        this.usn = usn;
        this.department = department;
        this.semester = semester;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }
}
