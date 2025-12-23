package be.kdg.int5.banditbackend.game.port.in.session.move;

public interface MakeMoveUseCase {

    MakeMoveResult makeMove(MakeMoveCommand command);

}
