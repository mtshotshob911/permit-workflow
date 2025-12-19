package za.gov.dedect.workflow.jdbc.mapper;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CountRowMapper implements RowMapper<Integer> {

    public static final String COUNT = "COUNT";

    public Integer mapRow(ResultSet resultSet, int rowNum)
                    throws SQLException {
            return resultSet.getInt(COUNT);
        }

}
