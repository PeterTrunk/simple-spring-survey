package hu.mik.pte.prog5.survey.repository;

import hu.mik.pte.prog5.survey.entity.SurveyResponse;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, Long> {

    Optional<SurveyResponse> findBySurveyIdAndRespondentId(Long surveyId, Long respondentId);

    long countBySurveyId(Long surveyId);

    @EntityGraph(attributePaths = "respondent")
    List<SurveyResponse> findBySurveyIdOrderBySubmittedAtDesc(Long surveyId);

    @EntityGraph(attributePaths = "survey")
    List<SurveyResponse> findByRespondentIdOrderBySubmittedAtDesc(Long respondentId);

    @EntityGraph(attributePaths = "survey")
    Optional<SurveyResponse> findByIdAndRespondentId(Long id, Long respondentId);

    @Query("select r.survey.id as surveyId, count(r) as cnt from SurveyResponse r "
        + "where r.survey.id in :ids group by r.survey.id")
    List<SurveyCount> countBySurveyIds(@Param("ids") Collection<Long> ids);

    interface SurveyCount {
        Long getSurveyId();
        Long getCnt();
    }
}
