package br.com.lastro.lastro_backend.domain;

import br.com.lastro.lastro_backend.rules.CompanyRole;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
    name = "carrier_members",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_carrier_member",
        columnNames = {"carrier_id", "user_id"}
    )
)
public class CompanyMember {

  // ── Identity ───────────────────────────────────────────────────────────────

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(updatable = false, nullable = false)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "carrier_id", nullable = false)
  private Company carrier;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  // ── Role ───────────────────────────────────────────────────────────────────

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  @Builder.Default
  private CompanyRole role = CompanyRole.SELLER;

  // ── Granular permission overrides ──────────────────────────────────────────
  // null = use role default | true/false = explicit override

  @Column
  private Boolean canViewMargin;

  @Column
  private Boolean canEditPricing;

  @Column
  private Boolean canSendProposal;

  @Column
  private Boolean canApproveDiscount;

  @Column
  private Boolean canAccessReports;

  @Column
  private Boolean canManageUsers;

  // ── Control ────────────────────────────────────────────────────────────────

  @Column(nullable = false)
  @Builder.Default
  private boolean isActive = true;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @LastModifiedDate
  @Column(insertable = false)
  private Instant updatedAt;
}