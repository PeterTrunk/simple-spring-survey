package hu.mik.pte.prog5.survey.structure;

import hu.mik.pte.prog5.survey.common.exception.ValidationException;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@Component
public class StructureCodec {
    private final JsonMapper mapper;

    public StructureCodec(JsonMapper mapper) {
        this.mapper = mapper;
    }

    public SurveyStructure parse(String json) {
        try{
            return mapper.readValue(json, SurveyStructure.class);
        } catch (JacksonException e) {
            throw new ValidationException("structure", "A kérdőív szerkezete nem értelmezhető");
        }
    }

    public Map<String, Object> parseAnswers(String json) {
        return mapper.readValue(json, new TypeReference<Map<String, Object>>() {});
    }

    public String write(Object value) {
        return mapper.writeValueAsString(value);
    }
}
