package br.com.lastro.lastro_backend.rules;
public enum CompanyRole {
  OWNER,        // acesso total + billing
  ADMIN,        // acesso total, sem billing
  COMMERCIAL,   // CRM, propostas, relatórios
  SELLER,       // clientes, cotações e próprias propostas
  OPERATIONAL,  // visualização de propostas aprovadas
  FINANCIAL     // valores, margens e relatórios
}