package com.example.mihucha.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import com.example.mihucha.R
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.HorizontalAlignment
import com.itextpdf.layout.properties.TextAlignment
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfHelper {

    fun generarPDF(
        context: Context,
        ingresos: String,
        gastos: String,
        balance: String,
        total: String,
        mayorCategoria: String
    ) {

        try {

            val carpetaDescargas =
                Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )

            val carpetaMiHucha =
                File(carpetaDescargas, "MiHucha")

            if (!carpetaMiHucha.exists()) {
                carpetaMiHucha.mkdirs()
            }

            val fecha =
                SimpleDateFormat(
                    "ddMMyyyy_HHmm",
                    Locale.getDefault()
                ).format(Date())

            val archivo =
                File(
                    carpetaMiHucha,
                    "MiHucha_$fecha.pdf"
                )

            val writer =
                PdfWriter(archivo)

            val pdfDocument =
                PdfDocument(writer)

            val document =
                Document(
                    pdfDocument,
                    PageSize.A4
                )

            document.setMargins(
                40f,
                35f,
                40f,
                35f
            )

            // COLORES
            val rosa =
                DeviceRgb(233, 106, 154)

            val rosaClaro =
                DeviceRgb(255, 240, 245)

            val verde =
                DeviceRgb(76, 175, 80)

            val negro =
                DeviceRgb(43, 43, 43)

            val gris =
                DeviceRgb(120, 120, 120)

            // LOGO
            val bitmap =
                BitmapFactory.decodeResource(
                    context.resources,
                    R.drawable.logo
                )

            val stream =
                ByteArrayOutputStream()

            bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                100,
                stream
            )

            val imageData =
                ImageDataFactory.create(stream.toByteArray())

            val logo =
                Image(imageData)

            logo.scaleToFit(85f, 85f)

            logo.setHorizontalAlignment(
                HorizontalAlignment.RIGHT
            )

            document.add(logo)

            // TITULO
            val titulo =
                Paragraph("MiHucha")
                    .setBold()
                    .setFontSize(34f)
                    .setFontColor(negro)
                    .setTextAlignment(TextAlignment.CENTER)

            document.add(titulo)

            val subtitulo =
                Paragraph("Informe financiero mensual")
                    .setFontSize(15f)
                    .setFontColor(gris)
                    .setTextAlignment(TextAlignment.CENTER)

            document.add(subtitulo)

            document.add(
                Paragraph("\n")
            )

            // LINEA ROSA
            val linea =
                Paragraph("━━━━━━━━━━━━━━━━━━━━━━━━━━")
                    .setFontColor(rosa)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(14f)

            document.add(linea)

            document.add(
                Paragraph("\n")
            )

            // TABLA PRINCIPAL
            val table =
                Table(2)

            table.useAllAvailableWidth()

            // INGRESOS
            table.addCell(

                Paragraph("💚 INGRESOS\n\n$ingresos")
                    .setBold()
                    .setFontSize(18f)
                    .setFontColor(verde)
                    .setBackgroundColor(rosaClaro)
                    .setPadding(25f)
                    .setBorder(
                        SolidBorder(
                            rosa,
                            1f
                        )
                    )
            )

            // GASTOS
            table.addCell(

                Paragraph("💸 GASTOS\n\n$gastos")
                    .setBold()
                    .setFontSize(18f)
                    .setFontColor(rosa)
                    .setBackgroundColor(rosaClaro)
                    .setPadding(25f)
                    .setBorder(
                        SolidBorder(
                            rosa,
                            1f
                        )
                    )
            )

            // BALANCE
            table.addCell(

                Paragraph("⚖ BALANCE\n\n$balance")
                    .setBold()
                    .setFontSize(18f)
                    .setFontColor(negro)
                    .setBackgroundColor(rosaClaro)
                    .setPadding(25f)
                    .setBorder(
                        SolidBorder(
                            rosa,
                            1f
                        )
                    )
            )

            // TRANSACCIONES
            table.addCell(

                Paragraph("📄 TRANSACCIONES\n\n$total")
                    .setBold()
                    .setFontSize(18f)
                    .setFontColor(negro)
                    .setBackgroundColor(rosaClaro)
                    .setPadding(25f)
                    .setBorder(
                        SolidBorder(
                            rosa,
                            1f
                        )
                    )
            )

            document.add(table)

            document.add(
                Paragraph("\n\n")
            )

            // CATEGORIA
            val categoriaTitulo =
                Paragraph("Mayor categoría de gasto")
                    .setBold()
                    .setFontColor(gris)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(14f)

            document.add(categoriaTitulo)

            val categoria =
                Paragraph(mayorCategoria)
                    .setBold()
                    .setFontColor(rosa)
                    .setFontSize(24f)
                    .setTextAlignment(TextAlignment.CENTER)

            document.add(categoria)

            document.add(
                Paragraph("\n\n")
            )

            // FRASE FINAL
            val frase =
                Paragraph("✨ Sigue cuidando tus finanzas poco a poco ✨")
                    .setFontColor(negro)
                    .setFontSize(14f)
                    .setTextAlignment(TextAlignment.CENTER)

            document.add(frase)

            document.add(
                Paragraph("\n")
            )

            // FECHA
            val fechaPDF =
                Paragraph(
                    SimpleDateFormat(
                        "dd/MM/yyyy  •  HH:mm",
                        Locale.getDefault()
                    ).format(Date())
                )
                    .setFontColor(gris)
                    .setFontSize(11f)
                    .setTextAlignment(TextAlignment.CENTER)

            document.add(fechaPDF)

            document.close()

            mostrarNotificacion(
                context,
                archivo.name,
                archivo
            )

        } catch (e: Exception) {

            e.printStackTrace()
        }
    }

    private fun mostrarNotificacion(
        context: Context,
        nombreArchivo: String,
        archivo: File
    ) {

        val channelId =
            "pdf_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel =
                NotificationChannel(
                    channelId,
                    "PDFs",
                    NotificationManager.IMPORTANCE_DEFAULT
                )

            val manager =
                context.getSystemService(
                    NotificationManager::class.java
                )

            manager.createNotificationChannel(channel)
        }

        val uri =
            FileProvider.getUriForFile(
                context,
                context.packageName + ".provider",
                archivo
            )

        val intent =
            Intent(Intent.ACTION_VIEW)

        intent.setDataAndType(
            uri,
            "application/pdf"
        )

        intent.flags =
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK

        val pendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

        val builder =
            NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("PDF descargado 📄")
                .setContentText(nombreArchivo)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

        try {

            NotificationManagerCompat
                .from(context)
                .notify(1, builder.build())

        } catch (e: SecurityException) {

            e.printStackTrace()
        }
    }
}