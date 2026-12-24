package com.gnoemes.shikimori.data.repository.report

import com.gnoemes.shikimori.data.network.AbuseApi
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.report.data.ReportRequest
import com.gnoemes.shikimori.entity.report.domain.ReportAnswer
import com.gnoemes.shikimori.entity.report.domain.ReportKind
import com.gnoemes.shikimori.entity.report.domain.ReportTarget
import io.reactivex.Single
import javax.inject.Inject

class ReportRepositoryImpl @Inject constructor(
        private val api: AbuseApi,
        private val reader: WriteAnswerReader
) : ReportRepository {

    override fun send(kind: ReportKind, target: ReportTarget, reason: String?): Single<WriteResult<ReportAnswer>> =
            api.send(kind.path, ReportRequest(target.id.takeIf { target.isComment }, target.id.takeUnless { target.isComment }, reason))
                    .map { answer ->
                        //the others are answered with an empty `{}`
                        reader.read(answer) { json -> if (kind == ReportKind.OFFTOPIC) reader.offtopic(json) else ReportAnswer() }
                    }
                    .onErrorReturn(reader::failed)
}
