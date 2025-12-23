package be.kdg.int5.banditbackend.game.port.out.session;

import be.kdg.int5.banditbackend.game.domain.session.Session;

public interface CreateSessionPort {

    Session create(Session session);

}
