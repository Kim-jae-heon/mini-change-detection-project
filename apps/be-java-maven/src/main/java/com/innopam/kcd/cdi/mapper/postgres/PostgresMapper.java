package com.innopam.kcd.cdi.mapper.postgres;

import java.util.ArrayList;

public interface PostgresMapper {

    ArrayList<String>   selectPartitionNamesOfTableName(String tableName);

}
