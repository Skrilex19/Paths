package repository;


import model.Vote;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long>{


}

