package hu.mik.pte.prog5.survey.service;

import hu.mik.pte.prog5.survey.dto.*;
import hu.mik.pte.prog5.survey.entity.AppUser;

import java.util.List;

public interface ResponseService {

    FillSurveyDto access(AppUser user, String code, String password);

    SubmitResultDto submit(AppUser user, String code, SubmitResponseRequestDto req);

    List<ResponseDetailDto> listForOwner(AppUser owner, Long surveyId);

    List<MyResponseSummaryDto> listMine(AppUser user);

    ResponseDetailDto getMine(AppUser user, Long responseId);
}
