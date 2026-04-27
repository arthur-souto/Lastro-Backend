package br.com.lastro.lastro_backend.domain;

import br.com.lastro.lastro_backend.rules.Plan;
import br.com.lastro.lastro_backend.rules.SizeRange;
import br.com.lastro.lastro_backend.rules.TaxRegime;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "carriers")
public class Company {

  // ── Identity ───────────────────────────────────────────────────────────────

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(updatable = false, nullable = false)
  private UUID id;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(nullable = false, length = 100, unique = true)
  private String slug;

  @Column(length = 14, nullable = false, unique = true)
  private String cnpj;

  @Column(length = 100)
  private String fantasyName;

  @Column(nullable = false)
  private SizeRange sizeRange;

  // ── Plan & billing ─────────────────────────────────────────────────────────

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Plan plan;

  @Column
  private Instant trialEndsAt;

  // ── Contact ────────────────────────────────────────────────────────────────

  @Column(nullable = false, length = 20)
  private String phoneNumber;

  @Column(length = 20)
  private String whatsappNumber;

  @Column(nullable = false, unique = true, length = 120)
  private String defaultEmail;

  // ── Fiscal data ────────────────────────────────────────────────────────────

  @Column(length = 20)
  private String stateRegistration;

  @Column(length = 20)
  private String municipalRegistration;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private TaxRegime taxRegime = TaxRegime.SIMPLES;

  @Column(length = 7)
  private String cnae;

  // ── Proposal branding ──────────────────────────────────────────────────────

  @Column(length = 500)
  private String logoUrl;

  @Column(length = 7)
  @Builder.Default
  private String primaryColor = "#1B3A5C";

  @Column(length = 100)
  private String proposalSignatureName;

  @Column(length = 100)
  private String proposalSignatureTitle;

  @Column(columnDefinition = "TEXT")
  private String proposalClosingText;

  // ── Commercial defaults ────────────────────────────────────────────────────

  @Column(nullable = false)
  @Builder.Default
  private Integer defaultPaymentTerms = 30;        // days

  @Column(nullable = false)
  @Builder.Default
  private Integer defaultProposalValidity = 5;     // business days

  @Column(precision = 5, scale = 2)
  private BigDecimal defaultMarginPct;

  @Column(precision = 5, scale = 2)
  private BigDecimal defaultInsurancePct;

  @Column(precision = 5, scale = 2)
  private BigDecimal defaultGrPct;

  // ── Control ────────────────────────────────────────────────────────────────

  @Column(columnDefinition = "boolean default true", nullable = false)
  @Builder.Default
  private boolean isActive = true;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @LastModifiedDate
  @Column(insertable = false)
  private Instant updatedAt;
}