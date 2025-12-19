package za.gov.dedect.workflow.dao.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import za.gov.dedect.workflow.dao.ProcessInstanceDao;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;

@Service
public class ProcessInstanceDaoImpl implements ProcessInstanceDao {

    @Autowired
   // @Qualifier("jdbcTemplate")
    private NamedParameterJdbcTemplate processEngineJdbcTemplate;


    @Override
    public List<ProcessInstanceDto> findProcessInstanceByUser(String UserName) {
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("user", UserName);
        List<Map<String, Object>> maps = processEngineJdbcTemplate.queryForList(findProcessInstanceByUserQuery(), new MapSqlParameterSource(stringMap));

        return mapResults(maps);
    }

    private List<ProcessInstanceDto> mapResults(List<Map<String, Object>> maps) {
        List<ProcessInstanceDto> processInstanceDtos = new ArrayList<>();
        for (Map<String, Object> map : maps) {
            ProcessInstanceDto dto = new ProcessInstanceDto((String) map.get("EMPLOYER"), (String) map.get("BUSINESS_KEY"), (String) map.get("GROUP_NAME"),
                    (String) map.get("CURRENT_NODE"), (String) map.get("CURRENT_STATE"), (String) map.get("ACTIVITY_CREATED_BY"), new Date(((Timestamp) map.get("ACTIVITY_CREATED_DATE")).getTime()),
                    (((BigDecimal) map.get("DELETED")).intValue() == 0) ? Boolean.FALSE : Boolean.TRUE, ((BigDecimal) map.get("PRIORITY")).intValue());
            dto.setProcessStatus((String) map.get("CURRENT_STATE"));
            dto.setAssignedUser((String) map.get("ASSIGN_USER"));
            if(map.get("ASSIGNED_DATE") != null) {
                dto.setAssignedDate(new Date(((Timestamp) map.get("ASSIGNED_DATE")).getTime()));
            }
            processInstanceDtos.add(dto);
        }

        return processInstanceDtos;
    }


    private String findProcessInstanceByUserQuery() {
        return "select p.EMPLOYER as EMPLOYER ,p.BUSINESS_KEY as BUSINESS_KEY ,grp.NAME as GROUP_NAME ,node.NAME as CURRENT_NODE, state.NAME as CURRENT_STATE, " +
                " act.CREATED_BY as ACTIVITY_CREATED_BY, act.CREATED_DATE as ACTIVITY_CREATED_DATE,p.DELETED as DELETED, p.PRIORITY as PRIORITY, usr.NAME as ASSIGN_USER, p.ASSIGNED_DATE as ASSIGNED_DATE " +
                " from PROCESS_ENGINE.PE_PROCESS_INSTANCE p " +
                " join PROCESS_ENGINE.PE_ACTIVITY act on p.PE_CURRENT_ACTIVITY_ID = act.id " +
                " left join PROCESS_ENGINE.PE_STATE state on act.PE_STATE_ID = state.id " +
                " join PROCESS_ENGINE.PE_NODE node on act.PE_TARGET_NODE_ID = node.id " +
                " join PROCESS_ENGINE.PE_USER usr on p.PE_ASSIGNED_USER_ID = usr.id " +
                " join PROCESS_ENGINE.PE_NODE_GROUP grp on p.PE_NODE_GROUP_ID = grp.id " +
                " where usr.name = :user";
    }
}
