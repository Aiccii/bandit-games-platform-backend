package be.kdg.int5.banditbackend.platform.adapters.out.achievements;


import be.kdg.int5.banditbackend.platform.domain.achievements.Achievements;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementsId;
import be.kdg.int5.banditbackend.platform.port.out.achievements.CreateAchievementsPort;
import be.kdg.int5.banditbackend.platform.port.out.achievements.DeleteAchievementsPort;
import be.kdg.int5.banditbackend.platform.port.out.achievements.LoadAchievementsPort;
import be.kdg.int5.banditbackend.platform.port.out.achievements.UpdateAchievementsPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class AchievementsJpaAdapter implements CreateAchievementsPort, LoadAchievementsPort, UpdateAchievementsPort, DeleteAchievementsPort {

    private final AchievementsJpaRepository repository;
    private final AchievementsMapper mapper;


    public AchievementsJpaAdapter(AchievementsJpaRepository repository, AchievementsMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }


    /**
     * creates a new achievement object after game is finished
     *
     * @param achievements the achievements that were gained in the game
     * @return the achievements object after it was successfully saved
     */
    @Override
    public Achievements createAchievements(Achievements achievements) {
        AchievementsJpaEntity jpaEntity = mapper.toJpaEntity(achievements);
        return mapper.toDomainEntity(repository.save(jpaEntity));
    }


    /**
     * read all achievements by their d
     *
     * @param achievementsId the id of the achievements
     * @return a single achievement object
     */
    @Override
    public Optional<AchievementsJpaEntity> loadAchievements(AchievementsId achievementsId) {
        return repository.findById(achievementsId.uuid());
    }


    /**
     * loads all achievements
     *
     * @return all unfiltered achievements
     */
    @Override
    public List<Achievements> loadAllAchievements() {
        return repository.findAll().stream()
                .map(mapper::toDomainEntity).toList();
    }


    /**
     * updates achievements after they were created
     *
     * @param achievements the achievement object to change the saved data
     * @return the updated achievement object
     */
    @Override
    public Achievements updateAchievements(Achievements achievements) {
        return null;
    }


    /**
     * deletes the achievements object
     *
     * @param achievements the object you want to delete
     */
    @Override
    public void deleteAchievements(Achievements achievements) {

    }

}
