package br.com.lastro.lastro_backend.dtos.response;

import br.com.lastro.lastro_backend.domain.Company;
import br.com.lastro.lastro_backend.domain.CompanyMember;
import br.com.lastro.lastro_backend.rules.CompanyRole;
import br.com.lastro.lastro_backend.rules.Plan;
import br.com.lastro.lastro_backend.rules.SizeRange;
import br.com.lastro.lastro_backend.rules.TaxRegime;

import java.time.Instant;
import java.util.UUID;

public record CreateCompanyResponse(

    // ── Identity ───────────────────────────────────────────────────────────────
    UUID    id,
    String  name,
    String  slug,
    String  cnpj,
    String  fantasyName,
    SizeRange sizeRange,

    // ── Plan & billing ─────────────────────────────────────────────────────────
    Plan    plan,
    Instant trialEndsAt,

    // ── Contact ────────────────────────────────────────────────────────────────
    String  phoneNumber,
    String  whatsappNumber,
    String  defaultEmail,

    // ── Fiscal ────────────────────────────────────────────────────────────────
    TaxRegime taxRegime,
    String    cnae,

    // ── Branding ──────────────────────────────────────────────────────────────
    String  logoUrl,
    String  primaryColor,

    // ── Owner info ────────────────────────────────────────────────────────────
    UUID       ownerId,
    String     ownerName,
    String     ownerEmail,
    CompanyRole ownerRole,

    // ── Control ───────────────────────────────────────────────────────────────
    boolean isActive,
    Instant createdAt

) {

  public static CreateCompanyResponse toResponse(
      Company company,
      CompanyMember owner
  ) {
    return new CreateCompanyResponse(

        // Identity
        company.getId(),
        company.getName(),
        company.getSlug(),
        company.getCnpj(),
        company.getFantasyName(),
        company.getSizeRange(),

        // Plan & billing
        company.getPlan(),
        company.getTrialEndsAt(),

        // Contact
        company.getPhoneNumber(),
        company.getWhatsappNumber(),
        company.getDefaultEmail(),

        // Fiscal
        company.getTaxRegime(),
        company.getCnae(),

        // Branding
        company.getLogoUrl(),
        company.getPrimaryColor(),

        // Owner info
        owner.getUser().getId(),
        owner.getUser().getFullName(),
        owner.getUser().getEmail(),
        owner.getRole(),

        // Control
        company.isActive(),
        company.getCreatedAt()
    );
  }
}