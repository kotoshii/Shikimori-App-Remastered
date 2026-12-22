package com.gnoemes.shikimori.di.comment.input

import com.gnoemes.shikimori.data.repository.editor.EditorRepository
import com.gnoemes.shikimori.data.repository.editor.EditorRepositoryImpl
import com.gnoemes.shikimori.di.comment.CommentModule
import com.gnoemes.shikimori.di.user.UserInteractorModule
import com.gnoemes.shikimori.domain.comment.CommentInputInteractor
import com.gnoemes.shikimori.domain.comment.CommentInputInteractorImpl
import dagger.Binds
import dagger.Module

/**
 * The comment input (P15-T1): its interactor and the editor's calls; the comments' repository and converter come
 * from [CommentModule], whether the user is signed in from [UserInteractorModule] (as `TopicListModule` has it).
 * `UserRepository` is bound for the whole app, the apis in `ApiModule`, the drafts' store is a singleton.
 */
@Module(includes = [CommentModule::class, UserInteractorModule::class])
interface CommentInputModule {

    @Binds
    fun bindInteractor(interactor: CommentInputInteractorImpl): CommentInputInteractor

    @Binds
    fun bindEditorRepository(repository: EditorRepositoryImpl): EditorRepository
}
