package br.com.lastro.lastro_backend.dtos.request;

import br.com.lastro.lastro_backend.domain.Company;
import br.com.lastro.lastro_backend.rules.Plan;
import br.com.lastro.lastro_backend.rules.SizeRange;
import br.com.lastro.lastro_backend.rules.TaxRegime;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateCompanyRequest(

    // ── Identity ───────────────────────────────────────────────────────────────

    @NotBlank(message = "Razão social é obrigatória")
    @Size(max = 200, message = "Razão social deve ter no máximo 200 caracteres")
    String name,

    @NotBlank(message = "CNPJ é obrigatório")
    @Pattern(regexp = "\\d{14}", message = "CNPJ deve conter exatamente 14 dígitos")
    String cnpj,

    @Size(max = 100, message = "Nome fantasia deve ter no máximo 100 caracteres")
    String fantasyName,

    @NotNull(message = "Porte da empresa é obrigatório")
    SizeRange sizeRange,

    // ── Plan ──────────────────────────────────────────────────────────────────

    @NotNull(message = "Plano é obrigatório")
    Plan plan,

    // ── Contact ───────────────────────────────────────────────────────────────

    @NotBlank(message = "Telefone é obrigatório")
    @Pattern(regexp = "\\d{10,11}", message = "Telefone deve conter 10 ou 11 dígitos")
    String phoneNumber,

    @Pattern(regexp = "\\d{10,11}", message = "WhatsApp deve conter 10 ou 11 dígitos")
    String whatsappNumber,

    @NotBlank(message = "E-mail padrão é obrigatório")
    @Email(message = "E-mail inválido")
    @Size(max = 120, message = "E-mail deve ter no máximo 120 caracteres")
    String defaultEmail,

    // ── Fiscal ────────────────────────────────────────────────────────────────

    @Size(max = 20, message = "Inscrição Estadual deve ter no máximo 20 caracteres")
    String stateRegistration,

    @Size(max = 20, message = "Inscrição Municipal deve ter no máximo 20 caracteres")
    String municipalRegistration,

    @NotNull(message = "Regime tributário é obrigatório")
    TaxRegime taxRegime,

    @Pattern(regexp = "\\d{7}", message = "CNAE deve conter exatamente 7 dígitos")
    String cnae,

    // ── Branding ──────────────────────────────────────────────────────────────

    @Size(max = 500, message = "URL do logo deve ter no máximo 500 caracteres")
    String logoUrl,

    @Pattern(regexp = "^#([A-Fa-f0-9]{6})$", message = "Cor primária deve ser um hex válido ex: #1B3A5C")
    String primaryColor,

    @Size(max = 100, message = "Nome da assinatura deve ter no máximo 100 caracteres")
    String proposalSignatureName,

    @Size(max = 100, message = "Cargo da assinatura deve ter no máximo 100 caracteres")
    String proposalSignatureTitle,

    String proposalClosingText,

    // ── Commercial defaults ───────────────────────────────────────────────────

    @Min(value = 0, message = "Prazo de pagamento não pode ser negativo")
    @Max(value = 120, message = "Prazo de pagamento deve ser no máximo 120 dias")
    Integer defaultPaymentTerms,

    @Min(value = 1, message = "Validade da proposta deve ser de pelo menos 1 dia")
    @Max(value = 30, message = "Validade da proposta deve ser no máximo 30 dias")
    Integer defaultProposalValidity,

    @DecimalMin(value = "0.00", message = "Margem não pode ser negativa")
    @DecimalMax(value = "999.99", message = "Margem não pode ultrapassar 999.99%")
    @Digits(integer = 3, fraction = 2, message = "Margem deve ter no máximo 3 dígitos inteiros e 2 decimais")
    BigDecimal defaultMarginPct,

    @DecimalMin(value = "0.00", message = "Taxa de seguro não pode ser negativa")
    @DecimalMax(value = "999.99", message = "Taxa de seguro não pode ultrapassar 999.99%")
    @Digits(integer = 3, fraction = 2, message = "Taxa de seguro deve ter no máximo 3 dígitos inteiros e 2 decimais")
    BigDecimal defaultInsurancePct,

    @DecimalMin(value = "0.00", message = "Taxa de GR não pode ser negativa")
    @DecimalMax(value = "999.99", message = "Taxa de GR não pode ultrapassar 999.99%")
    @Digits(integer = 3, fraction = 2, message = "Taxa de GR deve ter no máximo 3 dígitos inteiros e 2 decimais")
    BigDecimal defaultGrPct

) {

  public static Company toEntity(CreateCompanyRequest req) {
    return Company.builder()
        // Identity
        .name(req.name)
        .cnpj(req.cnpj)
        .fantasyName(req.fantasyName)
        .sizeRange(req.sizeRange)

        // Plan
        .plan(req.plan)

        // Contact
        .phoneNumber(req.phoneNumber)
        .whatsappNumber(req.whatsappNumber)
        .defaultEmail(req.defaultEmail)

        // Fiscal
        .stateRegistration(req.stateRegistration)
        .municipalRegistration(req.municipalRegistration)
        .taxRegime(req.taxRegime != null ? req.taxRegime : TaxRegime.SIMPLES)
        .cnae(req.cnae)

        // Branding
        .logoUrl(req.logoUrl)
        .primaryColor(req.primaryColor != null ? req.primaryColor : "#1B3A5C")
        .proposalSignatureName(req.proposalSignatureName)
        .proposalSignatureTitle(req.proposalSignatureTitle)
        .proposalClosingText(req.proposalClosingText)

        // Commercial defaults
        .defaultPaymentTerms(req.defaultPaymentTerms != null ? req.defaultPaymentTerms : 30)
        .defaultProposalValidity(req.defaultProposalValidity != null ? req.defaultProposalValidity : 5)
        .defaultMarginPct(req.defaultMarginPct)
        .defaultInsurancePct(req.defaultInsurancePct)
        .defaultGrPct(req.defaultGrPct)

        // Control
        .isActive(true)
        .build();
  }
}