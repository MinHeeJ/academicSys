package kr.ac.knue.cms.common.domain;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CommonRecordMapper {
    List<CommonRecord> findRecords(@Param("recordType") String recordType, @Param("filter") String filter, @Param("limit") int limit, @Param("offset") int offset);
    long countRecords(@Param("recordType") String recordType, @Param("filter") String filter);
    void upsertRecord(@Param("recordType") String recordType, @Param("naturalKey") String naturalKey, @Param("payloadJson") String payloadJson, @Param("statusCode") String statusCode, @Param("actor") String actor);
    void insertAudit(@Param("eventType") String eventType, @Param("recordType") String recordType, @Param("naturalKey") String naturalKey, @Param("payloadJson") String payloadJson, @Param("actor") String actor, @Param("requestId") String requestId);
    List<java.util.Map<String, Object>> findKorusFaculty();
    List<java.util.Map<String, Object>> findKorusOrganizations();
    List<java.util.Map<String, Object>> findKorusAppointments();
    Integer healthCheck();
    Integer countSuccessfulMigrations();
}
