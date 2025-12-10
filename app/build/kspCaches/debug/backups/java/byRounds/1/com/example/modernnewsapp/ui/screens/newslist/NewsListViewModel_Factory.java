package com.example.modernnewsapp.ui.screens.newslist;

import com.example.modernnewsapp.domain.usecase.GetNewsUseCase;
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
public final class NewsListViewModel_Factory implements Factory<NewsListViewModel> {
  private final Provider<GetNewsUseCase> getNewsUseCaseProvider;

  private final Provider<ToggleFavoriteUseCase> toggleFavoriteUseCaseProvider;

  public NewsListViewModel_Factory(Provider<GetNewsUseCase> getNewsUseCaseProvider,
      Provider<ToggleFavoriteUseCase> toggleFavoriteUseCaseProvider) {
    this.getNewsUseCaseProvider = getNewsUseCaseProvider;
    this.toggleFavoriteUseCaseProvider = toggleFavoriteUseCaseProvider;
  }

  @Override
  public NewsListViewModel get() {
    return newInstance(getNewsUseCaseProvider.get(), toggleFavoriteUseCaseProvider.get());
  }

  public static NewsListViewModel_Factory create(Provider<GetNewsUseCase> getNewsUseCaseProvider,
      Provider<ToggleFavoriteUseCase> toggleFavoriteUseCaseProvider) {
    return new NewsListViewModel_Factory(getNewsUseCaseProvider, toggleFavoriteUseCaseProvider);
  }

  public static NewsListViewModel newInstance(GetNewsUseCase getNewsUseCase,
      ToggleFavoriteUseCase toggleFavoriteUseCase) {
    return new NewsListViewModel(getNewsUseCase, toggleFavoriteUseCase);
  }
}
