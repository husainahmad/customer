package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.application.port.out.CampaignRepository;
import com.harmoni.pos.customer.application.port.out.CampaignRuleRepository;
import com.harmoni.pos.customer.application.port.out.VoucherRepository;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignRule;
import com.harmoni.pos.customer.domain.model.CampaignRuleType;
import com.harmoni.pos.customer.domain.model.CampaignStatus;
import com.harmoni.pos.customer.domain.model.CampaignType;
import com.harmoni.pos.customer.domain.model.Voucher;
import com.harmoni.pos.customer.domain.model.VoucherStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@MybatisTest
@Import({MyBatisCampaignRepository.class, MyBatisCampaignRuleRepository.class,
        MyBatisVoucherRepository.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:campaign_repo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MyBatisCampaignRepositoryTest {

    private static final Instant NOW = Instant.parse("2026-11-21T04:00:00Z");

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CampaignRepository campaigns;

    @Autowired
    private CampaignRuleRepository rules;

    @Autowired
    private VoucherRepository vouchers;

    @BeforeAll
    void initSchema() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new EncodedResource(
                    new ClassPathResource("sql/schema-test.sql"), StandardCharsets.UTF_8));
        }
    }

    @Test
    void campaign_canBeCreatedActivatedAndFoundRunning() {
        Campaign created = campaigns.save(Campaign.create("WELCOME", "Welcome", CampaignType.VOUCHER, null, null));
        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(CampaignStatus.DRAFT);
        assertThat(campaigns.findRunningAt(NOW)).isEmpty();

        campaigns.save(created.activate());

        assertThat(campaigns.findRunningAt(NOW)).hasSize(1);
        assertThat(campaigns.findRunningAt(NOW).get(0).getStatus()).isEqualTo(CampaignStatus.ACTIVE);
    }

    @Test
    void rules_areStoredByCampaign() {
        Campaign campaign = campaigns.save(Campaign.create("RULE_C", "With rule", CampaignType.DISCOUNT,
                null, null));
        rules.insert(CampaignRule.of(campaign.getId(), CampaignRuleType.MIN_SPEND, "1000"));

        assertThat(rules.findByCampaignId(campaign.getId())).hasSize(1);
        assertThat(rules.findByCampaignId(campaign.getId()).get(0).getRuleValue()).isEqualTo("1000");
    }

    @Test
    void voucher_canBeIssuedRedeemedAndRedemptionIsRecordedOnce() {
        Voucher issued = vouchers.save(Voucher.issue("V-CODE-1", 1L, 7L, null));
        assertThat(issued.getId()).isNotNull();
        assertThat(vouchers.findByCode("V-CODE-1")).isPresent();
        assertThat(vouchers.findByCustomerId(7L)).hasSize(1);

        Voucher redeemed = vouchers.save(issued.redeem(NOW));
        assertThat(redeemed.getStatus()).isEqualTo(VoucherStatus.REDEEMED);
        assertThat(redeemed.getRedeemedAt()).isNotNull();

        vouchers.recordRedemption(redeemed.getId(), 77);
        assertThat(vouchers.existsRedemptionByOrderId(77)).isTrue();
        assertThat(vouchers.existsRedemptionByOrderId(78)).isFalse();
    }
}
