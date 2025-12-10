-if class com.example.modernnewsapp.data.remote.dto.NewsResponse
-keepnames class com.example.modernnewsapp.data.remote.dto.NewsResponse
-if class com.example.modernnewsapp.data.remote.dto.NewsResponse
-keep class com.example.modernnewsapp.data.remote.dto.NewsResponseJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
