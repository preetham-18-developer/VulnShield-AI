package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "remediation_tasks", indexes = {
        @Index(name = "idx_remediation_task_status", columnList = "status"),
        @Index(name = "idx_remediation_task_due", columnList = "due_at")
})
public class RemediationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private RemediationPlan plan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "remediation_action_id", nullable = false)
    private RemediationAction remediationAction;

    @Column(name = "short_description", nullable = false, length = 250)
    private String shortDescription;

    @Column(name = "assigned_team", length = 150)
    private String assignedTeam;

    @Column(name = "assigned_to", length = 150)
    private String assignedTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RemediationTaskStatus status = RemediationTaskStatus.OPEN;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "scheduled_start")
    private Instant scheduledStart;

    @Column(name = "scheduled_end")
    private Instant scheduledEnd;

    @Column(name = "servicenow_sys_id", length = 100)
    private String serviceNowSysId;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;
}
