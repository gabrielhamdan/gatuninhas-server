package org.gatuninhas.api.controller;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.ChangeUserPasswordRequest;
import org.gatuninhas.api.dto.CompleteRegistrationRequest;
import org.gatuninhas.api.dto.CreateInvitationRequest;
import org.gatuninhas.api.dto.ListUsersResponse;
import org.gatuninhas.api.dto.RecoverUserPasswordRequest;
import org.gatuninhas.api.dto.ResetUserPasswordRequest;
import org.gatuninhas.api.dto.SetUserEnabledRequest;
import org.gatuninhas.api.dto.UpdateUserRequest;
import org.gatuninhas.api.dto.UserDetail;
import org.gatuninhas.api.dto.UserInvitationDetail;
import org.gatuninhas.api.model.User;
import org.gatuninhas.api.service.UserService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Usuário", description = "CRUD principal de usuários do sistema")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
	
	private final UserService userService;
	
	@Operation(summary = "Pesquisa usuários", description = "Admin pesquisa todos os usuários cadastrados e devolve num objeto paginado.")
	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiPaginationDto<ListUsersResponse>> findAll(@PageableDefault(sort = {"id"}) Pageable pageable) {
		return ResponseEntity.ok(userService.findAll(pageable));
	}
	
	@Operation(summary = "Ativa/inativa usuário", description = "Admin altera o status de ativação do usuário.")
	@PutMapping("/toggle-enabled")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiGenericResponse> setEnabled(@Valid @RequestBody SetUserEnabledRequest request) {
		userService.setEnabled(request);
		return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Usuário alterado com sucesso."));
	}

	@Operation(summary = "Recupera senha", description = "Envia e-mail para recuperação de senha caso o e-mail informado esteja cadastrado para algum usuário ativo.")
	@PostMapping("/recover-password")
	public ResponseEntity<ApiGenericResponse> recoverPassword(@Valid @RequestBody RecoverUserPasswordRequest request) {
		userService.recoverPassword(request);
		return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "E-mail para redefinição de senha enviado com sucesso."));
	}

	@Operation(summary = "Redefine senha", description = "Redefine a senha a partir de um link de redefinição válido.")
	@PostMapping("/reset-password")
	public ResponseEntity<ApiGenericResponse> resetPassword(@Valid @RequestBody ResetUserPasswordRequest request) {
		userService.resetPassword(request);
		return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Senha redefinida com sucesso."));
	}
	
	@Operation(summary = "Altera senha", description = "Altera a senha do usuário, validando sua senha antiga.")
	@PostMapping("/change-password")
	public ResponseEntity<ApiGenericResponse> changePassword(@AuthenticationPrincipal User current, @Valid @RequestBody ChangeUserPasswordRequest request) {
		userService.changePassword(current.getId(), request);
		return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Senha alterada com sucesso."));
	}

	@Operation(summary = "Altera usuário", description = "Altera o cadastro de um usuário.")
	@PutMapping
	public ResponseEntity<UserDetail> update(@AuthenticationPrincipal User current, @Valid @RequestBody UpdateUserRequest request) {
		return ResponseEntity.ok(userService.update(current.getId(), request));
	}
	
	@Operation(summary = "Pré-cadastra usuário", description = "Admin dispara um link para o usuário concluir seu cadastro.")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiGenericResponse> invite(@Valid @RequestBody CreateInvitationRequest request) {
		userService.invite(request);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Usuário cadastrado com sucesso."));
    }
	
	@Operation(summary = "Conclui pré-cadastro", description = "Conclui o pré-cadastro de um usuário com um link de cadastro válido.")
    @PostMapping("/register/{token}")
    public ResponseEntity<UserInvitationDetail> acceptInvitation(@PathVariable("token") String token) {
        return ResponseEntity.ok(userService.acceptInvitation(token));
    }

	@Operation(summary = "Cadastra usuário", description = "Finaliza o cadastro de um usuário com um link de cadastro válido.")
    @PostMapping("/register")
    public ResponseEntity<ApiGenericResponse> register(@Valid @RequestBody CompleteRegistrationRequest request) {
		userService.register(request);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.CREATED, "Usuário cadastrado com sucesso."));
    }

}
