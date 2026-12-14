package no.uutilsynet.testlab2testing.styringsdata

import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDate
import no.uutilsynet.testlab2.constants.BotOekningType
import no.uutilsynet.testlab2.constants.Klagetype
import no.uutilsynet.testlab2.constants.Reaksjonstype
import no.uutilsynet.testlab2.constants.ResultatKlage
import no.uutilsynet.testlab2.constants.StyringsdataKontrollStatus
import no.uutilsynet.testlab2testing.common.Constants.ZONEID_OSLO
import org.springframework.jdbc.core.DataClassRowMapper
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class StyringsdataDAO(private val jdbcTemplate: NamedParameterJdbcTemplate) {

  // ===== Extension Functions =====
  fun Timestamp.toLocalDate(): LocalDate = this.toInstant().atZone(ZONEID_OSLO).toLocalDate()

  fun Timestamp?.toLocalDateOrNull() = this?.toInstant()?.atZone(ZONEID_OSLO)?.toLocalDate()

  fun LocalDate?.toTimestampNullable() = this?.atStartOfDay()?.let { Timestamp.valueOf(it) }

  // ===== SQL Column Constants =====
  companion object {
    private const val COMMON_COLUMNS =
        """
            id,
            kontroll_id,
            ansvarleg,
            oppretta,
            frist,
            varsel_sendt_dato,
            status,
            foerebels_rapport_sendt_dato,
            svar_foerebels_rapport_dato,
            endelig_rapport_dato,
            kontroll_avslutta_dato,
            rapport_publisert_dato,
            reaksjon,
            paalegg_reaksjon,
            paalegg_klage_reaksjon,
            bot_reaksjon,
            bot_klage_reaksjon,
            paalegg_id,
            paalegg_klage_id,
            bot_id,
            bot_klage_id,
            sist_lagra
        """

    private const val LOEYSING_COLUMNS = "loeysing_id," + COMMON_COLUMNS
  }

  fun getStyringsdataByKontrollId(kontrollId: Int): List<StyringsdataListElement> =
      queryLoeysingTable("where kontroll_id = :kontrollId", mapOf("kontrollId" to kontrollId))

  fun getStyringsdataLoeysingById(styringsdataId: Int): List<StyringsdataListElement> =
      queryLoeysingTable("where id = :id", mapOf("id" to styringsdataId))

  fun getStyringsdataKontroll(styringsdataId: Int): List<Styringsdata.Kontroll> =
      queryKontrollTable("where id = :id", mapOf("id" to styringsdataId))

  fun findStyringsdataKontroll(kontrollId: Int): Styringsdata.Kontroll? =
      queryKontrollTable("where kontroll_id = :kontroll_id", mapOf("kontroll_id" to kontrollId))
          .firstOrNull()

  fun findStyringsdataLoeysing(kontrollId: Int): List<StyringsdataListElement> =
      queryLoeysingTable("where kontroll_id = :kontrollId", mapOf("kontrollId" to kontrollId))

  fun getPaalegg(id: Int): Styringsdata.Loeysing.Paalegg? =
      jdbcTemplate.queryForObject(
          "select id, vedtak_dato, frist from styringsdata_loeysing_paalegg where id = :id",
          mapOf("id" to id),
          DataClassRowMapper.newInstance(Styringsdata.Loeysing.Paalegg::class.java))

  fun getBot(id: Int): Styringsdata.Loeysing.Bot? =
      jdbcTemplate.queryForObject(
          """
            select
                id, beloep_dag, oeking_etter_dager, oekning_type, oeking_sats, 
                vedtak_dato, start_dato, slutt_dato, kommentar
            from styringsdata_loeysing_bot 
              where id = :id"""
              .trimIndent(),
          mapOf("id" to id),
      ) { rs, _ ->
        Styringsdata.Loeysing.Bot(
            id = rs.getInt("id"),
            beloepDag = rs.getInt("beloep_dag"),
            oekingEtterDager = rs.getInt("oeking_etter_dager"),
            oekningType = BotOekningType.valueOf(rs.getString("oekning_type")),
            oekingSats = rs.getInt("oeking_sats"),
            vedtakDato = rs.getTimestamp("vedtak_dato").toLocalDate(),
            startDato = rs.getTimestamp("start_dato").toLocalDate(),
            sluttDato = rs.getTimestamp("slutt_dato").toLocalDateOrNull(),
            kommentar = rs.getString("kommentar"))
      }

  fun getKlage(id: Int): Styringsdata.Loeysing.Klage? =
      jdbcTemplate.queryForObject(
          """
            select
                id, klage_mottatt_dato, klage_avgjort_dato, resultat_klage_tilsyn, 
                klage_dato_departement, resultat_klage_departement
            from styringsdata_loeysing_klage 
              where id = :id"""
              .trimIndent(),
          mapOf("id" to id),
      ) { rs, _ ->
        Styringsdata.Loeysing.Klage(
            id = rs.getInt("id"),
            klageMottattDato = rs.getTimestamp("klage_mottatt_dato").toLocalDate(),
            klageAvgjortDato = rs.getTimestamp("klage_avgjort_dato").toLocalDateOrNull(),
            resultatKlageTilsyn =
                rs.getString("resultat_klage_tilsyn")?.let { ResultatKlage.valueOf(it) },
            klageDatoDepartement =
                rs.getTimestamp("klage_dato_departement")
                    ?.toInstant()
                    ?.atZone(ZONEID_OSLO)
                    ?.toLocalDate(),
            resultatKlageDepartement =
                rs.getString("resultat_klage_departement")?.let { ResultatKlage.valueOf(it) })
      }

  @Transactional
  fun createStyringsdataLoeysing(styringsdata: Styringsdata.Loeysing): Result<Int> = runCatching {
    val paaleggId = styringsdata.kontrollReaction.paalegg?.let { insertPaalegg(it) }
    val paaleggKlageId =
        styringsdata.kontrollReaction.paaleggKlage?.let { insertKlage(it, Klagetype.paalegg) }
    val botId = styringsdata.kontrollReaction.bot?.let { insertBot(it) }
    val botKlageId = styringsdata.kontrollReaction.botKlage?.let { insertKlage(it, Klagetype.bot) }
    val sistLagra = Timestamp.from(Instant.now())

    val params =
        buildLoeysingParams(styringsdata)
            .toMutableMap()
            .apply {
              put("paalegg_id", paaleggId)
              put("paalegg_klage_id", paaleggKlageId)
              put("bot_id", botId)
              put("bot_klage_id", botKlageId)
              put("kontroll_id", styringsdata.kontrollId)
              put("loeysing_id", styringsdata.loeysingId)
              put("sist_lagra", sistLagra)
            }
            .toMap()

    insertStyringsdataInternal("styringsdata_loeysing", params)
  }

  @Transactional
  fun updateStyringsdataLoeysing(id: Int, styringsdata: Styringsdata.Loeysing) {
    val paaleggId =
        styringsdata.kontrollReaction.paalegg?.let {
          if (it.id != null) updatePaalegg(it) else insertPaalegg(it)
        }
    val paaleggKlageId =
        styringsdata.kontrollReaction.paaleggKlage?.let {
          if (it.id != null) updateKlage(it) else insertKlage(it, Klagetype.paalegg)
        }
    val botId =
        styringsdata.kontrollReaction.bot?.let {
          if (it.id != null) updateBot(it) else insertBot(it)
        }
    val botKlageId =
        styringsdata.kontrollReaction.botKlage?.let {
          if (it.id != null) updateKlage(it) else insertKlage(it, Klagetype.bot)
        }
    val sistLagra = Timestamp.from(Instant.now())

    val params =
        buildLoeysingParams(styringsdata)
            .toMutableMap()
            .apply {
              put("id", id)
              put("paalegg_id", paaleggId)
              put("paalegg_klage_id", paaleggKlageId)
              put("bot_id", botId)
              put("bot_klage_id", botKlageId)
              put("sist_lagra", sistLagra)
            }
            .toMap()

    updateStyringsdataInternal("styringsdata_loeysing", params)
  }

  @Transactional
  fun createStyringsdataKontroll(styringsdata: Styringsdata.Kontroll): Result<Int> = runCatching {
    val sistLagra = Timestamp.from(Instant.now())

    val params =
        buildKontrollParams(styringsdata)
            .toMutableMap()
            .apply {
              put("kontroll_id", styringsdata.kontrollId)
              put("sist_lagra", sistLagra)
            }
            .toMap()

    insertStyringsdataInternal("styringsdata_kontroll", params)
  }

  @Transactional
  fun updateStyringsdataKontroll(id: Int, styringsdata: Styringsdata.Kontroll) {
    val sistLagra = Timestamp.from(Instant.now())

    val params =
        buildKontrollParams(styringsdata)
            .toMutableMap()
            .apply {
              put("id", id)
              put("sist_lagra", sistLagra)
            }
            .toMap()

    updateStyringsdataInternal("styringsdata_kontroll", params)
  }

  fun getAllStyringsdata(): List<StyringsdataListElement> {
    return queryLoeysingTable("", emptyMap()).sortedBy { it.sistLagra }
  }

  // ===== Internal Insert/Update Helpers =====
  private fun insertStyringsdataInternal(table: String, params: Map<String, Any?>): Int {
    val valuesList = params.keys.joinToString(", ") { ":$it" }
    val columnsList = params.keys.joinToString(", ")
    val sql = "insert into $table ($columnsList) values ($valuesList) returning id"

    return jdbcTemplate.queryForObject(sql, params, Int::class.java)!!
  }

  private fun updateStyringsdataInternal(table: String, params: Map<String, Any?>) {
    params["id"] as? Int ?: throw IllegalArgumentException("ID is required for update")
    val setClause = params.keys.filter { it != "id" }.joinToString(", ") { "$it = :$it" }

    val sql = "update $table set $setClause where id = :id"
    jdbcTemplate.update(sql, params)
  }

  private fun insertPaalegg(paalegg: Styringsdata.Loeysing.Paalegg): Int {
    val id =
        jdbcTemplate.queryForObject(
            "insert into styringsdata_loeysing_paalegg (vedtak_dato, frist) values (:vedtak_dato, :frist) returning id",
            mapOf(
                "vedtak_dato" to Timestamp.valueOf(paalegg.vedtakDato.atStartOfDay()),
                "frist" to paalegg.frist.toTimestampNullable()),
            Int::class.java)!!

    return id
  }

  private fun updatePaalegg(paalegg: Styringsdata.Loeysing.Paalegg): Int {
    jdbcTemplate.update(
        "update styringsdata_loeysing_paalegg set vedtak_dato = :vedtak_dato, frist = :frist where id = :id",
        mapOf(
            "id" to paalegg.id,
            "vedtak_dato" to Timestamp.valueOf(paalegg.vedtakDato.atStartOfDay()),
            "frist" to paalegg.frist.toTimestampNullable()))

    return paalegg.id!!
  }

  private fun insertKlage(klage: Styringsdata.Loeysing.Klage, klagetype: Klagetype): Int {
    val id =
        jdbcTemplate.queryForObject(
            """
        insert into styringsdata_loeysing_klage (
          klage_type, klage_mottatt_dato, klage_avgjort_dato, resultat_klage_tilsyn, klage_dato_departement, resultat_klage_departement
        ) values (
          :klage_type, :klage_mottatt_dato, :klage_avgjort_dato, :resultat_klage_tilsyn, :klage_dato_departement, :resultat_klage_departement
        ) returning id
      """
                .trimIndent(),
            mapOf(
                "klage_type" to klagetype.name,
                "klage_mottatt_dato" to Timestamp.valueOf(klage.klageMottattDato.atStartOfDay()),
                "klage_avgjort_dato" to klage.klageAvgjortDato.toTimestampNullable(),
                "resultat_klage_tilsyn" to klage.resultatKlageTilsyn?.name,
                "klage_dato_departement" to klage.klageDatoDepartement.toTimestampNullable(),
                "resultat_klage_departement" to klage.resultatKlageDepartement?.name),
            Int::class.java)!!

    return id
  }

  private fun updateKlage(klage: Styringsdata.Loeysing.Klage): Int {
    val sql =
        """
            update styringsdata_loeysing_klage set
                klage_mottatt_dato = :klage_mottatt_dato,
                klage_avgjort_dato = :klage_avgjort_dato,
                resultat_klage_tilsyn = :resultat_klage_tilsyn,
                klage_dato_departement = :klage_dato_departement,
                resultat_klage_departement = :resultat_klage_departement
            where id = :id
          """

    val params =
        mapOf(
            "id" to klage.id,
            "klage_mottatt_dato" to Timestamp.valueOf(klage.klageMottattDato.atStartOfDay()),
            "klage_avgjort_dato" to klage.klageAvgjortDato.toTimestampNullable(),
            "resultat_klage_tilsyn" to klage.resultatKlageTilsyn?.name,
            "klage_dato_departement" to klage.klageDatoDepartement.toTimestampNullable(),
            "resultat_klage_departement" to klage.resultatKlageDepartement?.name)

    jdbcTemplate.update(sql, params)

    return klage.id!!
  }

  private fun insertBot(bot: Styringsdata.Loeysing.Bot): Int {
    val id =
        jdbcTemplate.queryForObject(
            """ 
              insert into styringsdata_loeysing_bot (
                beloep_dag, oeking_etter_dager, oekning_type, oeking_sats, vedtak_dato, start_dato, slutt_dato, kommentar
              ) values (
                :beloep_dag, :oeking_etter_dager, :oekning_type, :oeking_sats, :vedtak_dato, :start_dato, :slutt_dato, :kommentar
              )            
              returning id
          """
                .trimIndent(),
            mapOf(
                "beloep_dag" to bot.beloepDag,
                "oeking_etter_dager" to bot.oekingEtterDager,
                "oekning_type" to bot.oekningType.name,
                "oeking_sats" to bot.oekingSats,
                "vedtak_dato" to Timestamp.valueOf(bot.vedtakDato.atStartOfDay()),
                "start_dato" to Timestamp.valueOf(bot.startDato.atStartOfDay()),
                "slutt_dato" to bot.sluttDato.toTimestampNullable(),
                "kommentar" to bot.kommentar),
            Int::class.java)!!

    return id
  }

  private fun updateBot(bot: Styringsdata.Loeysing.Bot): Int {
    jdbcTemplate.update(
        """
        update styringsdata_loeysing_bot set
          beloep_dag = :beloep_dag,
          oeking_etter_dager = :oeking_etter_dager,
          oekning_type = :oekning_type,
          oeking_sats = :oeking_sats,
          vedtak_dato = :vedtak_dato,
          start_dato = :start_dato,
          slutt_dato = :slutt_dato,
          kommentar = :kommentar
        where id = :id
        """
            .trimIndent(),
        mapOf(
            "id" to bot.id,
            "beloep_dag" to bot.beloepDag,
            "oeking_etter_dager" to bot.oekingEtterDager,
            "oekning_type" to bot.oekningType.name,
            "oeking_sats" to bot.oekingSats,
            "vedtak_dato" to Timestamp.valueOf(bot.vedtakDato.atStartOfDay()),
            "start_dato" to Timestamp.valueOf(bot.startDato.atStartOfDay()),
            "slutt_dato" to bot.sluttDato.toTimestampNullable(),
            "kommentar" to bot.kommentar))

    return bot.id!!
  }

  // ===== Helper Functions =====
  private fun buildLoeysingParams(styringsdata: Styringsdata.Loeysing): Map<String, Any?> =
      mapOf(
          "ansvarleg" to styringsdata.ansvarleg,
          "oppretta" to Timestamp.valueOf(styringsdata.oppretta.atStartOfDay()),
          "frist" to Timestamp.valueOf(styringsdata.frist.atStartOfDay()),
          "varsel_sendt_dato" to styringsdata.eventDates.varselSendtDato.toTimestampNullable(),
          "status" to styringsdata.status?.name,
          "foerebels_rapport_sendt_dato" to
              styringsdata.eventDates.foerebelsRapportSendtDato.toTimestampNullable(),
          "svar_foerebels_rapport_dato" to
              styringsdata.eventDates.svarFoerebelsRapportDato.toTimestampNullable(),
          "endelig_rapport_dato" to
              styringsdata.eventDates.endeligRapportDato.toTimestampNullable(),
          "kontroll_avslutta_dato" to
              styringsdata.eventDates.kontrollAvsluttaDato.toTimestampNullable(),
          "rapport_publisert_dato" to
              styringsdata.eventDates.rapportPublisertDato.toTimestampNullable(),
          "reaksjon" to styringsdata.kontrollReaction.reaksjon.name,
          "paalegg_reaksjon" to styringsdata.kontrollReaction.paaleggReaksjon.name,
          "paalegg_klage_reaksjon" to styringsdata.kontrollReaction.paaleggKlageReaksjon.name,
          "bot_reaksjon" to styringsdata.kontrollReaction.botReaksjon.name,
          "bot_klage_reaksjon" to styringsdata.kontrollReaction.botKlageReaksjon.name,
          "paalegg_id" to styringsdata.kontrollReaction.paaleggId,
          "paalegg_klage_id" to styringsdata.kontrollReaction.paaleggKlageId,
          "bot_id" to styringsdata.kontrollReaction.botId,
          "bot_klage_id" to styringsdata.kontrollReaction.botKlageId,
      )

  private fun buildKontrollParams(styringsdata: Styringsdata.Kontroll): Map<String, Any?> =
      mapOf(
          "ansvarleg" to styringsdata.ansvarleg,
          "oppretta" to styringsdata.oppretta.toTimestampNullable(),
          "frist" to styringsdata.frist.toTimestampNullable(),
          "varsel_sendt_dato" to styringsdata.eventDates.varselSendtDato.toTimestampNullable(),
          "status" to styringsdata.status?.name,
          "foerebels_rapport_sendt_dato" to
              styringsdata.eventDates.foerebelsRapportSendtDato.toTimestampNullable(),
          "svar_foerebels_rapport_dato" to
              styringsdata.eventDates.svarFoerebelsRapportDato.toTimestampNullable(),
          "endelig_rapport_dato" to
              styringsdata.eventDates.endeligRapportDato.toTimestampNullable(),
          "kontroll_avslutta_dato" to
              styringsdata.eventDates.kontrollAvsluttaDato.toTimestampNullable(),
          "rapport_publisert_dato" to
              styringsdata.eventDates.rapportPublisertDato.toTimestampNullable(),
          "reaksjon" to styringsdata.kontrollReaction?.reaksjon?.name,
          "paalegg_reaksjon" to styringsdata.kontrollReaction?.paaleggReaksjon?.name,
          "paalegg_klage_reaksjon" to styringsdata.kontrollReaction?.paaleggKlageReaksjon?.name,
          "bot_reaksjon" to styringsdata.kontrollReaction?.botReaksjon?.name,
          "bot_klage_reaksjon" to styringsdata.kontrollReaction?.botKlageReaksjon?.name,
          "paalegg_id" to styringsdata.kontrollReaction?.paaleggId,
          "paalegg_klage_id" to styringsdata.kontrollReaction?.paaleggKlageId,
          "bot_id" to styringsdata.kontrollReaction?.botId,
          "bot_klage_id" to styringsdata.kontrollReaction?.botKlageId,
      )

  private val styringsdataListElementRowMapper = { rs: ResultSet, _: Int ->
    StyringsdataListElement(
        id = rs.getInt("id"),
        kontrollId = rs.getInt("kontroll_id"),
        ansvarleg = rs.getString("ansvarleg"),
        oppretta = rs.getTimestamp("oppretta").toLocalDate(),
        frist = rs.getTimestamp("frist").toLocalDate(),
        status =
            rs.getString("status")
                .takeUnless { rs.wasNull() }
                ?.let { StyringsdataKontrollStatus.valueOf(it) },
        eventDates =
            EventDates(
                varselSendtDato = rs.getTimestamp("varsel_sendt_dato").toLocalDateOrNull(),
                foerebelsRapportSendtDato =
                    rs.getTimestamp("foerebels_rapport_sendt_dato").toLocalDateOrNull(),
                svarFoerebelsRapportDato =
                    rs.getTimestamp("svar_foerebels_rapport_dato").toLocalDateOrNull(),
                endeligRapportDato = rs.getTimestamp("endelig_rapport_dato").toLocalDateOrNull(),
                kontrollAvsluttaDato =
                    rs.getTimestamp("kontroll_avslutta_dato").toLocalDateOrNull(),
                rapportPublisertDato =
                    rs.getTimestamp("rapport_publisert_dato").toLocalDateOrNull(),
            ),
        loeysingId = rs.getInt("loeysing_id"),
        kontrollReaction =
            KontrollReaction(
                reaksjon = Reaksjonstype.valueOf(rs.getString("reaksjon")),
                paaleggReaksjon = Reaksjonstype.valueOf(rs.getString("paalegg_reaksjon")),
                paaleggKlageReaksjon =
                    Reaksjonstype.valueOf(rs.getString("paalegg_klage_reaksjon")),
                botReaksjon = Reaksjonstype.valueOf(rs.getString("bot_reaksjon")),
                botKlageReaksjon = Reaksjonstype.valueOf(rs.getString("bot_klage_reaksjon")),
                paaleggId = rs.getInt("paalegg_id").takeUnless { rs.wasNull() },
                paalegg = null, // Will be fetched separately
                paaleggKlageId = rs.getInt("paalegg_klage_id").takeUnless { rs.wasNull() },
                paaleggKlage = null, // Will be fetched separately
                botId = rs.getInt("bot_id").takeUnless { rs.wasNull() },
                bot = null, // Will be fetched separately
                botKlageId = rs.getInt("bot_klage_id").takeUnless { rs.wasNull() },
                botKlage = null, // Will be fetched separately
            ),
        sistLagra = rs.getTimestamp("sist_lagra").toInstant())
  }

  private fun mapToKontroll(rs: ResultSet): Styringsdata.Kontroll =
      Styringsdata.Kontroll(
          id = rs.getInt("id"),
          kontrollId = rs.getInt("kontroll_id"),
          ansvarleg = rs.getString("ansvarleg"),
          oppretta = rs.getTimestamp("oppretta").toLocalDateOrNull(),
          frist = rs.getTimestamp("frist").toLocalDateOrNull(),
          status =
              rs.getString("status")
                  .takeUnless { rs.wasNull() }
                  ?.let { StyringsdataKontrollStatus.valueOf(it) },
          eventDates =
              EventDates(
                  varselSendtDato = rs.getTimestamp("varsel_sendt_dato").toLocalDateOrNull(),
                  foerebelsRapportSendtDato =
                      rs.getTimestamp("foerebels_rapport_sendt_dato").toLocalDateOrNull(),
                  svarFoerebelsRapportDato =
                      rs.getTimestamp("svar_foerebels_rapport_dato").toLocalDateOrNull(),
                  endeligRapportDato = rs.getTimestamp("endelig_rapport_dato").toLocalDateOrNull(),
                  kontrollAvsluttaDato =
                      rs.getTimestamp("kontroll_avslutta_dato").toLocalDateOrNull(),
                  rapportPublisertDato =
                      rs.getTimestamp("rapport_publisert_dato").toLocalDateOrNull(),
              ),
          sistLagra = rs.getTimestamp("sist_lagra")?.toInstant(),
          kontrollReaction =
              let {
                val reaksjon =
                    rs.getString("reaksjon")
                        .takeUnless { rs.wasNull() }
                        ?.let { Reaksjonstype.valueOf(it) }
                val paaleggReaksjon =
                    rs.getString("paalegg_reaksjon")
                        .takeUnless { rs.wasNull() }
                        ?.let { Reaksjonstype.valueOf(it) }
                val paaleggKlageReaksjon =
                    rs.getString("paalegg_klage_reaksjon")
                        .takeUnless { rs.wasNull() }
                        ?.let { Reaksjonstype.valueOf(it) }
                val botReaksjon =
                    rs.getString("bot_reaksjon")
                        .takeUnless { rs.wasNull() }
                        ?.let { Reaksjonstype.valueOf(it) }
                val botKlageReaksjon =
                    rs.getString("bot_klage_reaksjon")
                        .takeUnless { rs.wasNull() }
                        ?.let { Reaksjonstype.valueOf(it) }

                if (reaksjon != null &&
                    paaleggReaksjon != null &&
                    paaleggKlageReaksjon != null &&
                    botReaksjon != null &&
                    botKlageReaksjon != null) {
                  KontrollReaction(
                      reaksjon = reaksjon,
                      paaleggReaksjon = paaleggReaksjon,
                      paaleggKlageReaksjon = paaleggKlageReaksjon,
                      botReaksjon = botReaksjon,
                      botKlageReaksjon = botKlageReaksjon,
                      paaleggId = rs.getInt("paalegg_id").takeUnless { rs.wasNull() },
                      paalegg = null, // Will be fetched separately
                      paaleggKlageId = rs.getInt("paalegg_klage_id").takeUnless { rs.wasNull() },
                      paaleggKlage = null, // Will be fetched separately
                      botId = rs.getInt("bot_id").takeUnless { rs.wasNull() },
                      bot = null, // Will be fetched separately
                      botKlageId = rs.getInt("bot_klage_id").takeUnless { rs.wasNull() },
                      botKlage = null // Will be fetched separately
                      )
                } else null
              },
      )

  private val styringsdataKontrollRowMapper = { rs: ResultSet, _: Int -> mapToKontroll(rs) }

  // ===== Generic Query Methods =====
  private fun queryLoeysingTable(
      whereClause: String,
      params: Map<String, Any?>
  ): List<StyringsdataListElement> =
      jdbcTemplate.query(
          "select $LOEYSING_COLUMNS from styringsdata_loeysing $whereClause".trimIndent(),
          params,
          styringsdataListElementRowMapper)

  private fun queryKontrollTable(
      whereClause: String,
      params: Map<String, Any?>
  ): List<Styringsdata.Kontroll> =
      jdbcTemplate.query(
          "select $COMMON_COLUMNS from styringsdata_kontroll $whereClause".trimIndent(),
          params,
          styringsdataKontrollRowMapper)

  private fun queryLoeysingTableForKontroll(
      whereClause: String,
      params: Map<String, Any?>
  ): List<StyringsdataListElement> =
      jdbcTemplate.query(
          "select $COMMON_COLUMNS from styringsdata_kontroll $whereClause".trimIndent(),
          params,
          styringsdataListElementRowMapper)
}
