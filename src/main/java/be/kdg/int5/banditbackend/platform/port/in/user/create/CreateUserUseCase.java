package be.kdg.int5.banditbackend.platform.port.in.user.create;

import be.kdg.int5.banditbackend.platform.domain.user.User;

public interface CreateUserUseCase {

    /**
     * method to create user from the command after asserting
     * @param command the command we get including the entity
     * @return a new created user
     */
    User createUser(CreateUserCommand command);

}


// steps : create port -> create command -> create use case ->
// -> implement use case in core pkg ( create the jpa adapter methods )
// -> use implementation in RestController