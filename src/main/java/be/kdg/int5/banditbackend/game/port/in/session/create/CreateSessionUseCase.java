package be.kdg.int5.banditbackend.game.port.in.session.create;

import be.kdg.int5.banditbackend.game.domain.session.Session;

public interface CreateSessionUseCase {

    Session createSession(CreateSessionCommand command);

}
