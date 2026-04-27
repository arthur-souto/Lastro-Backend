package br.com.lastro.lastro_backend.controller;

import br.com.lastro.lastro_backend.config.security.UserPrincipal;
import br.com.lastro.lastro_backend.dtos.request.SignUpRequest;
import br.com.lastro.lastro_backend.dtos.response.SignUpResponse;
import br.com.lastro.lastro_backend.dtos.response.UserDetailsResponse;
import br.com.lastro.lastro_backend.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UsersController {

  private final UserService usersService;

  @PostMapping("/sign-up")
  public SignUpResponse signUp(@RequestBody @Valid SignUpRequest req, HttpServletResponse response) {
    return usersService.signUp(req, response);
  }

  @GetMapping("/me")
  public UserDetailsResponse me(Authentication authentication) {
    final var principal = (UserPrincipal) authentication.getPrincipal();
    return usersService.myInformations(principal);
  }

}
