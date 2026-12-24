package com.gnoemes.shikimori.domain.report

import com.gnoemes.shikimori.data.repository.report.ReportRepository
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.report.domain.ReportAnswer
import com.gnoemes.shikimori.entity.report.domain.ReportKind
import com.gnoemes.shikimori.entity.report.domain.ReportTarget
import com.gnoemes.shikimori.utils.applySingleSchedulers
import io.reactivex.Single
import javax.inject.Inject

class ReportInteractorImpl @Inject constructor(
        private val repository: ReportRepository
) : ReportInteractor {

    //the write folds its errors into the result, so only the threads are set here
    override fun send(kind: ReportKind, target: ReportTarget, reason: String?): Single<WriteResult<ReportAnswer>> =
            repository.send(kind, target, reason)
                    .applySingleSchedulers()
}
