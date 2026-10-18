package org.gatuninhas.api.dto;

import org.gatuninhas.api.model.UserInvitation;

public record UserInvitationDetail(
			String name,
			String email
		) {

	public static UserInvitationDetail of(UserInvitation invitation) {
		return new UserInvitationDetail(invitation.getName(), invitation.getEmail());
	}
	
}
