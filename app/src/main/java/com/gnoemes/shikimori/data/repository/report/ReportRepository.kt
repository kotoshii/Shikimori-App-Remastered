package com.gnoemes.shikimori.data.repository.report

import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.report.domain.ReportAnswer
import com.gnoemes.shikimori.entity.report.domain.ReportKind
import com.gnoemes.shikimori.entity.report.domain.ReportTarget
import io.reactivex.Single

interface ReportRepository {

    /** Never fails: what it came to is a [WriteResult]. */
    fun send(kind: ReportKind, target: ReportTarget, reason: String?): Single<WriteResult<ReportAnswer>>
}
