-if class com.example.modernnewsapp.data.remote.dto.NewsDto
-keepnames class com.example.modernnewsapp.data.remote.dto.NewsDto
-if class com.example.modernnewsapp.data.remote.dto.NewsDto
-keep class com.example.modernnewsapp.data.remote.dto.NewsDtoJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
