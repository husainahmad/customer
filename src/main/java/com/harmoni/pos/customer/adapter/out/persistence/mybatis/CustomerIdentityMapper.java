package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerIdentityEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface CustomerIdentityMapper {

    Optional<CustomerIdentityEntity> findByProviderAndExternalId(@Param("provider") String provider,
                                                                 @Param("externalId") String externalId);

    int insert(CustomerIdentityEntity entity);
}
