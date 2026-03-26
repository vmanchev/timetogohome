package com.timetogohome

import okhttp3.OkHttpClient
import okhttp3.Request
import com.google.transit.realtime.GtfsRealtime
import java.util.Calendar
import java.util.TimeZone

suspend fun fetchArrivals(): List<Arrival> {
    val client = OkHttpClient()
    val request = Request.Builder().url("https://gtfs.sofiatraffic.bg/api/v1/trip-updates").build()
    
    val response = client.newCall(request).execute()
    val bytes = response.body?.bytes() ?: return emptyList()
    val feed = GtfsRealtime.FeedMessage.parseFrom(bytes)

    return feed.entityList
        .filter { it.hasTripUpdate() && it.tripUpdate.trip.routeId == "A81" }
        .map { entity ->
            val filteredStops = entity.tripUpdate.stopTimeUpdateList.filter { it.stopId == "A1394" }
            
            // In Protobuf Lite, we modify sub-messages by building them separately
            val updatedTripUpdate = entity.tripUpdate.toBuilder()
                .clearStopTimeUpdate()
                .addAllStopTimeUpdate(filteredStops)
                .build()
                
            entity.toBuilder().setTripUpdate(updatedTripUpdate).build()
        }
        .filter { it.tripUpdate.stopTimeUpdateCount > 0 }
        .sortedBy { it.tripUpdate.getStopTimeUpdate(0).arrival.time }
        .map { entity ->
            val time = entity.tripUpdate.getStopTimeUpdate(0).arrival.time
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.timeInMillis = time * 1000
            val hours = calendar.get(Calendar.HOUR_OF_DAY)
            val minutes = calendar.get(Calendar.MINUTE)
            Arrival(String.format("%02d:%02d", hours, minutes))
        }
}