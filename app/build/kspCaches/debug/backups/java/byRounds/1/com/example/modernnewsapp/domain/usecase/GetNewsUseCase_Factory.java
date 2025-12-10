package com.example.modernnewsapp.domain.usecase;

import com.example.modernnewsapp.domain.repository.NewsRepository;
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
public final class GetNewsUseCase_Factory implements Factory<GetNewsUseCase> {
  private final Provider<NewsRepository> repositoryProvider;

  public GetNewsUseCase_Factory(Provider<NewsRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetNewsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetNewsUseCase_Factory create(Provider<NewsRepository> repositoryProvider) {
    return new GetNewsUseCase_Factory(repositoryProvider);
  }

  public static GetNewsUseCase newInstance(NewsRepository repository) {
    return new GetNewsUseCase(repository);
  }
}
