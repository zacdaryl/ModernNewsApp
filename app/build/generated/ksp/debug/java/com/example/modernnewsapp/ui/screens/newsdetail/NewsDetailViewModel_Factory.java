package com.example.modernnewsapp.ui.screens.newsdetail;

import androidx.lifecycle.SavedStateHandle;
import com.example.modernnewsapp.domain.repository.NewsRepository;
import com.example.modernnewsapp.domain.usecase.ToggleFavoriteUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class NewsDetailViewModel_Factory implements Factory<NewsDetailViewModel> {
  private final Provider<NewsRepository> repositoryProvider;

  private final Provider<ToggleFavoriteUseCase> toggleFavoriteUseCaseProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public NewsDetailViewModel_Factory(Provider<NewsRepository> repositoryProvider,
      Provider<ToggleFavoriteUseCase> toggleFavoriteUseCaseProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.repositoryProvider = repositoryProvider;
    this.toggleFavoriteUseCaseProvider = toggleFavoriteUseCaseProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public NewsDetailViewModel get() {
    return newInstance(repositoryProvider.get(), toggleFavoriteUseCaseProvider.get(), savedStateHandleProvider.get());
  }

  public static NewsDetailViewModel_Factory create(Provider<NewsRepository> repositoryProvider,
      Provider<ToggleFavoriteUseCase> toggleFavoriteUseCaseProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new NewsDetailViewModel_Factory(repositoryProvider, toggleFavoriteUseCaseProvider, savedStateHandleProvider);
  }

  public static NewsDetailViewModel newInstance(NewsRepository repository,
      ToggleFavoriteUseCase toggleFavoriteUseCase, SavedStateHandle savedStateHandle) {
    return new NewsDetailViewModel(repository, toggleFavoriteUseCase, savedStateHandle);
  }
}
