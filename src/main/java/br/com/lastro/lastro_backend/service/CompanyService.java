package br.com.lastro.lastro_backend.service;

import br.com.lastro.lastro_backend.config.security.UserPrincipal;
import br.com.lastro.lastro_backend.domain.Company;
import br.com.lastro.lastro_backend.domain.CompanyMember;
import br.com.lastro.lastro_backend.dtos.request.CreateCompanyRequest;
import br.com.lastro.lastro_backend.dtos.response.CreateCompanyResponse;
import br.com.lastro.lastro_backend.exceptions.ConflictException;
import br.com.lastro.lastro_backend.repository.CompanyMembersRepository;
import br.com.lastro.lastro_backend.repository.CompanyRepository;
import br.com.lastro.lastro_backend.rules.CompanyRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class CompanyService {

  private final CompanyRepository companyRepository;
  private final CompanyMembersRepository companyMembersRepository;

  private static final int TRIAL_PERIOD_MONTHS = 3;

  @Transactional
  public CreateCompanyResponse createCompany(CreateCompanyRequest req, UserPrincipal principal) {


    if (companyRepository.existsByCnpj(req.cnpj())) {
      throw new ConflictException("CNPJ já cadastrado");
    }

    if (companyRepository.existsByDefaultEmail(req.defaultEmail())) {
      throw new ConflictException("E-mail já cadastrado");
    }

    final var company = CreateCompanyRequest.toEntity(req);

    company.setSlug(generateUniqueSlug(company.getName()));
    company.setTrialEndsAt(
        LocalDate.now()
            .plusMonths(TRIAL_PERIOD_MONTHS)
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
    );

    final var savedCompany = companyRepository.save(company);

    final var owner = CompanyMember.builder()
        .carrier(savedCompany)
        .user(principal.user())
        .role(CompanyRole.OWNER)
        .isActive(true)
        .build();

    final var savedOwner = companyMembersRepository.save(owner);

    return CreateCompanyResponse.toResponse(savedCompany, savedOwner);
  }

  private String generateUniqueSlug(String name) {
    final var base = toSlug(name);

    if (!companyRepository.existsBySlug(base)) {
      return base;
    }

    // append suffix until unique: silva-transportes-1, silva-transportes-2...
    int suffix = 1;
    String candidate;
    do {
      candidate = base + "-" + suffix;
      suffix++;
    } while (companyRepository.existsBySlug(candidate));

    return candidate;
  }

  private String toSlug(String name) {
    return Normalizer.normalize(name, Normalizer.Form.NFD)
        .replaceAll("\\p{InCombiningDiacriticalMarks}", "")
        .toLowerCase()
        .trim()
        .replaceAll("[^a-z0-9\\s-]", "")
        .replaceAll("\\s+", "-")
        .replaceAll("-{2,}", "-")   // collapse double dashes
        .replaceAll("^-|-$", "");   // strip leading/trailing dashes
  }
}