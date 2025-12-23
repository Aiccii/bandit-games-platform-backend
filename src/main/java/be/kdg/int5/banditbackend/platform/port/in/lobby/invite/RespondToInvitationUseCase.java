package be.kdg.int5.banditbackend.platform.port.in.lobby.invite;

public interface RespondToInvitationUseCase {

    /**
     * Responds to a lobby invitation (accept or decline)
     *
     * @param command contains the invitation id, responder id, and whether to accept
     * @return the result containing the outcome
     */
    RespondToInvitationResult respond(RespondToInvitationCommand command);

}
