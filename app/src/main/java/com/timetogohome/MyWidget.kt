package com.timetogohome

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MyWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, glanceId: GlanceId) {
        val arrivals = try {
            withContext(Dispatchers.IO) {
                fetchArrivals()
            }
        } catch (e: Exception) {
            emptyList()
        }
        
        provideContent {
            LazyColumn(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .appWidgetBackground()
                    .padding(16.dp)
            ) {
                item {
                    Text("Bus A81 - Stop A1394")
                }
                if (arrivals.isNotEmpty()) {
                    items(arrivals) { arrival ->
                        Text(arrival.time)
                    }
                } else {
                    item {
                        Text("No arrivals found")
                    }
                }
            }
        }
    }
}

class MyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MyWidget()
}