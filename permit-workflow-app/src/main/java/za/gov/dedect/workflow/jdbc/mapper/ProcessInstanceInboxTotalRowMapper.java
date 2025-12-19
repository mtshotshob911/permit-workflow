package za.gov.dedect.workflow.jdbc.mapper;

import org.springframework.jdbc.core.RowMapper;
import za.gov.dedect.workflow.dto.ProcessInstanceInboxTotalDto;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ProcessInstanceInboxTotalRowMapper implements RowMapper<ProcessInstanceInboxTotalDto>{

    public static final String CASE_TYPE = "CASE_TYPE";
    public static final String ROLE = "ROLE";
    public static final String TOTAL = "TOTAL";

    @Override
    public ProcessInstanceInboxTotalDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        ProcessInstanceInboxTotalDto processInstanceInboxTotalDto = new ProcessInstanceInboxTotalDto();
        processInstanceInboxTotalDto.setCaseType(resultSet.getString(CASE_TYPE));
        processInstanceInboxTotalDto.setRole(resultSet.getString(ROLE));
        processInstanceInboxTotalDto.setTotalCount(resultSet.getBigDecimal(TOTAL));
        return processInstanceInboxTotalDto;
    }
}
