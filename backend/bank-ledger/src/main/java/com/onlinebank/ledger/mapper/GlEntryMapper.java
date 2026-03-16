package com.onlinebank.ledger.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.ledger.entity.GlEntry;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface GlEntryMapper extends BaseMapper<GlEntry> {
    @Insert("INSERT INTO t_gl_entry(journal_id, gl_account_id, debit_amount, credit_amount, currency, summary, created_at) " +
            "VALUES(#{journalId}, #{glAccountId}, #{debitAmount}, #{creditAmount}, #{currency}, #{summary}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertEntry(GlEntry entry);

    @Select("SELECT * FROM t_gl_entry WHERE journal_id = #{journalId} ORDER BY id")
    List<GlEntry> findByJournalId(@Param("journalId") Long journalId);

    @Select("SELECT COALESCE(SUM(debit_amount), 0) FROM t_gl_entry WHERE journal_id = #{journalId}")
    BigDecimal sumDebitByJournalId(@Param("journalId") Long journalId);

    @Select("SELECT COALESCE(SUM(credit_amount), 0) FROM t_gl_entry WHERE journal_id = #{journalId}")
    BigDecimal sumCreditByJournalId(@Param("journalId") Long journalId);

    @Select("SELECT COALESCE(SUM(debit_amount), 0) FROM t_gl_entry WHERE gl_account_id = #{glAccountId}")
    BigDecimal totalDebitByGlAccount(@Param("glAccountId") Long glAccountId);

    @Select("SELECT COALESCE(SUM(credit_amount), 0) FROM t_gl_entry WHERE gl_account_id = #{glAccountId}")
    BigDecimal totalCreditByGlAccount(@Param("glAccountId") Long glAccountId);
}
