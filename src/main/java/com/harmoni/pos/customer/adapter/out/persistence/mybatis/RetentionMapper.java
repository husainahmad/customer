package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionActivityRow;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionCohortRow;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionCustomerRow;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionOverviewRow;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionSegmentRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Mapper
public interface RetentionMapper {

    RetentionOverviewRow overview(@Param("brandId") Integer brandId,
                                  @Param("storeId") Integer storeId,
                                  @Param("atRiskDays") int atRiskDays,
                                  @Param("lapsedDays") int lapsedDays);

    RetentionActivityRow activity(@Param("brandId") Integer brandId,
                                  @Param("storeId") Integer storeId,
                                  @Param("from") Instant from,
                                  @Param("to") Instant to);

    List<RetentionSegmentRow> segmentDistribution(@Param("brandId") Integer brandId,
                                                  @Param("storeId") Integer storeId);

    List<RetentionCohortRow> cohorts(@Param("brandId") Integer brandId,
                                     @Param("from") Instant from,
                                     @Param("to") Instant to);

    List<RetentionCustomerRow> retentionCustomers(@Param("brandId") Integer brandId,
                                                  @Param("storeId") Integer storeId,
                                                  @Param("segment") String segment,
                                                  @Param("inactiveDays") Integer inactiveDays,
                                                  @Param("minSpend") BigDecimal minSpend,
                                                  @Param("optInOnly") boolean optInOnly,
                                                  @Param("limit") int limit,
                                                  @Param("offset") long offset);

    long countRetentionCustomers(@Param("brandId") Integer brandId,
                                 @Param("storeId") Integer storeId,
                                 @Param("segment") String segment,
                                 @Param("inactiveDays") Integer inactiveDays,
                                 @Param("minSpend") BigDecimal minSpend,
                                 @Param("optInOnly") boolean optInOnly);

    BigDecimal redemptionRate(@Param("brandId") Integer brandId,
                              @Param("since") Instant since);
}
