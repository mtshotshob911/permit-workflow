package za.gov.dedect.workflow.dao.impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import za.gov.dedect.workflow.dao.InboxDao;
import za.gov.dedect.workflow.dto.ProcessInstanceInboxTotalDto;
import za.gov.dedect.workflow.jdbc.mapper.CountRowMapper;

import java.math.BigDecimal;
import java.util.*;

@Service
public class InboxDaoImpl implements InboxDao{

    public static final String CASE_TYPE = "CASE_TYPE";
    public static final String ROLE = "ROLE";
    public static final String TOTAL = "TOTAL";

    @Autowired
   // @Qualifier("jdbcTemplate")
    private NamedParameterJdbcTemplate processEngineJdbcTemplate;

    @Override
    public Integer countProcessInstanceByRole(String role) {
        Map<String, String> stringMap = new HashMap<>();
        stringMap.put("role", role);
        return  processEngineJdbcTemplate.queryForObject(getCountProcessInstanceByRoleQuery(),new MapSqlParameterSource(stringMap), new CountRowMapper() );
    }


    @Override
    public Integer countProcessInstanceByRoleAndEmployerIn(String role, Collection<String> employers) {
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("role", role);
        stringMap.put("employers", employers);
        return  processEngineJdbcTemplate.queryForObject(getCountProcessInstanceByRoleAndEmployerIn(),new MapSqlParameterSource(stringMap), new CountRowMapper() );
    }

    @Override
    public List<ProcessInstanceInboxTotalDto> getProcessInstanceInboxTotal(String role) {
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("role", role);
        List<Map<String, Object>> maps = processEngineJdbcTemplate.queryForList(getProcessInstanceInboxTotal(), new MapSqlParameterSource(stringMap));
        return mapResults(maps);

    }

    private  List<ProcessInstanceInboxTotalDto> mapResults(List<Map<String, Object>> maps) {
        List<ProcessInstanceInboxTotalDto> processInstanceInboxTotalDtos = new ArrayList<>();
        for (Map<String, Object> row : maps) {
            ProcessInstanceInboxTotalDto processInstanceInboxTotalDto = new ProcessInstanceInboxTotalDto();
            processInstanceInboxTotalDto.setCaseType((String)row.get(CASE_TYPE));
            processInstanceInboxTotalDto.setRole((String)row.get(ROLE));
            processInstanceInboxTotalDto.setTotalCount((BigDecimal) (row.get(TOTAL)));
            processInstanceInboxTotalDtos.add(processInstanceInboxTotalDto);
        }
        return processInstanceInboxTotalDtos;
    }

    @Override
    public List<ProcessInstanceInboxTotalDto> getProcessInstanceInboxBpaTotal(String caseType, String role, Collection<String> bpaStates) {
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("caseType", caseType);
        stringMap.put("role", role);
        stringMap.put("states", bpaStates);
        List<Map<String, Object>> maps = processEngineJdbcTemplate.queryForList(getProcessInstanceInboxBpaTotal(), new MapSqlParameterSource(stringMap));
        return mapResults(maps);
    }


    private String getCountProcessInstanceByRoleQuery(){
        return " select count(1) as COUNT from PE_PROCESS_INSTANCE pro  " +
                " JOIN PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID " +
                " JOIN PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID " +
                " JOIN PE_ROLE role on role.ID = node.PE_ROLE_ID  " +
                " where role.NAME = :role and PRO.PE_ASSIGNED_USER_ID IS NULL";
    }
    private String getCountProcessInstanceByRoleAndEmployerIn(){
        return "select count(1) as COUNT from PE_PROCESS_INSTANCE pro " +
                " JOIN PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID " +
                " JOIN PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID " +
                " JOIN PE_ROLE role on role.ID = node.PE_ROLE_ID  " +
                " where role.NAME = :role and PRO.employer in (:employers) and PRO.PE_ASSIGNED_USER_ID IS NULL";
    }

    private String getProcessInstanceInboxBpaTotal() {
        return "select cs.CASE_TYPE AS CASE_TYPE, role.name AS ROLE,count(*) AS TOTAL from PROCESS_ENGINE.PE_PROCESS_INSTANCE pro  " +
                        " JOIN  PROCESS_ENGINE.PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID " +
                        " JOIN  PROCESS_ENGINE.PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID " +
                        " JOIN  PROCESS_ENGINE.PE_ROLE role on role.ID = node.PE_ROLE_ID  " +
                        " JOIN  PROCESS_ENGINE.PE_STATE state on state.ID = activity.PE_STATE_ID " +
                        " JOIN  PENSION_CASE_MANAGEMENT.P_CASE cs on cs.CASE_REFERENCE = pro.BUSINESS_KEY " +
                        " where pro.PE_ASSIGNED_USER_ID IS NULL AND cs.CASE_TYPE = :caseType and role.name = :role and state.NAME IN (:states) " +
                        " GROUP BY cs.CASE_TYPE, role.name";
    }
    private String getProcessInstanceInboxTotal() {
        return "select cs.CASE_TYPE AS CASE_TYPE, role.name AS ROLE,count(*) AS TOTAL from PROCESS_ENGINE.PE_PROCESS_INSTANCE pro " +
                        "   JOIN  PROCESS_ENGINE.PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID " +
                        "   JOIN  PROCESS_ENGINE.PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID " +
                        "   JOIN  PROCESS_ENGINE.PE_ROLE role on role.ID = node.PE_ROLE_ID " +
                        "   JOIN  PENSION_CASE_MANAGEMENT.P_CASE cs on cs.CASE_REFERENCE = pro.BUSINESS_KEY " +
                        "   where pro.PE_ASSIGNED_USER_ID IS NULL AND role.name =  :role " +
                        "   GROUP BY cs.CASE_TYPE, role.name";
    }

}
