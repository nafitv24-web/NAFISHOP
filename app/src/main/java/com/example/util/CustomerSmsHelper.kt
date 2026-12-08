package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.ui.components.toIntOrNull

object CustomerSmsHelper {

    const val SPONSOR_HEADER = "সৌজন্যে নাফি এন্ড নাজমুল টেলিকম"
    const val SPONSOR_URL = "https://nfiptvserver.blogspot.com/"
    const val SPONSOR_FOOTER = "সৌজন্যে নাফি এন্ড নাজমুল টেলিকম\nhttps://nfiptvserver.blogspot.com/"

    private const val PREF_NAME = "nafi_khata_sms_prefs"
    private const val KEY_DUE_QUOTE_INDEX = "due_quote_rotation_index"

    private val DUE_REMINDER_QUOTES = listOf(
        "লক্ষ টাকা দান করার চেয়ে এক টাকা ঋণ পরিশোধ করা উত্তম",
        "ঋণ হলো বান্দার প্রাপ্য হক, যা পাওনাদার মাফ না করলে বা পরিশোধ না করলে দায় থেকে যায়।",
        "ঋণ পরিশোধ না করা পর্যন্ত মুমিনের রূহ ঋণের সাথে আটকে থাকার কথা তিরমিজির বর্ণনায় এসেছে, আর সামর্থ্য থাকা সত্ত্বেও ঋণ পরিশোধে গড়িমসি করাকে জুলুম বলা হয়েছে।"
    )

    @Synchronized
    fun getNextDueQuote(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val currentIndex = prefs.getInt(KEY_DUE_QUOTE_INDEX, 0).coerceAtLeast(0) % DUE_REMINDER_QUOTES.size
        val quote = DUE_REMINDER_QUOTES[currentIndex]
        val nextIndex = (currentIndex + 1) % DUE_REMINDER_QUOTES.size
        prefs.edit().putInt(KEY_DUE_QUOTE_INDEX, nextIndex).apply()
        return quote
    }

    fun appendDueQuoteAtBottom(context: Context, baseMessage: String): String {
        val quote = getNextDueQuote(context)
        return buildString {
            append(baseMessage.trimEnd())
            appendLine()
            appendLine("-------------------------")
            append(quote)
        }
    }

    fun buildDueCustomerReminderMessage(
        context: Context,
        customerName: String,
        shopName: String,
        dueAmount: Double,
        currency: String = "৳",
        invoiceNumber: String? = null,
        urgentTone: Boolean = false
    ): String {
        val formattedAmount = dueAmount.toIntOrNull()?.toString() ?: String.format(java.util.Locale.US, "%.1f", dueAmount)
        val base = if (dueAmount < -0.01) {
            val absAmt = (-dueAmount).toIntOrNull()?.toString() ?: String.format(java.util.Locale.US, "%.1f", -dueAmount)
            "শ্রদ্ধেয় $customerName, $shopName এ আপনার জমা/অগ্রিম ব্যালেন্স রয়েছে $currency$absAmt টাকা (আপনি পাবেন)। ধন্যবাদ।\n-------------------------\n$SPONSOR_FOOTER"
        } else if (!invoiceNumber.isNullOrBlank()) {
            "শ্রদ্ধেয় $customerName, $shopName এ আপনার মেমো #$invoiceNumber বাবদ বকেয়া $currency$formattedAmount টাকা বাকি আছে। দ্রুত পরিশোধের অনুরোধ রইল। ধন্যবাদ।\n-------------------------\n$SPONSOR_FOOTER"
        } else if (urgentTone) {
            "শ্রদ্ধেয় $customerName, $shopName এ আপনার মোট বাকি আছে $currency$formattedAmount। অনুগ্রহ করে দ্রুত পরিশোধ করার অনুরোধ রইল। ধন্যবাদ।\n-------------------------\n$SPONSOR_FOOTER"
        } else {
            "শ্রদ্ধেয় $customerName, $shopName এ আপনার মোট বকেয়া বাকি আছে $currency$formattedAmount। অনুগ্রহ করে সুবিধামতো পরিশোধ করার অনুরোধ রইল। ধন্যবাদ।\n-------------------------\n$SPONSOR_FOOTER"
        }
        return if (dueAmount > 0.01) appendDueQuoteAtBottom(context, base) else base
    }

    /**
     * Builds the complete customer message containing:
     * - Shop Name & Phone
     * - Customer Name
     * - Memo Number
     * - Purchased Products breakdown with quantities, rates & totals
     * - Subtotal & Discount (if any)
     * - Sale Total (সর্বমোট প্রদেয়)
     * - Paid Amount (জমা / পরিশোধিত)
     * - Today's New Due (আজকের নতুন বাকি)
     * - Previous Due (পূর্বের বাকি ছিল)
     * - Total Current Due (সর্বমোট বর্তমান বকেয়া)
     * - Payment Method (পেমেন্ট মাধ্যম)
     * - Sponsor Footer with link
     */
    fun buildDueSaleMessage(
        shopName: String,
        shopPhone: String,
        customerName: String,
        invoiceNo: String?,
        purchasedItemsSummary: String,
        subTotal: Double = 0.0,
        discount: Double = 0.0,
        saleTotal: Double,
        paidAmount: Double,
        todayNewDue: Double,
        previousDue: Double,
        totalCurrentDue: Double,
        paymentMethod: String = "বাকি (Credit)",
        currency: String = "৳"
    ): String {
        return buildString {
            appendLine("🏪 $shopName")
            if (shopPhone.isNotBlank()) {
                appendLine("মোবাইল: $shopPhone")
            }
            appendLine("-------------------------")
            appendLine("প্রিয় $customerName,")
            if (!invoiceNo.isNullOrBlank()) {
                appendLine("মেমো নং: $invoiceNo")
            }
            if (purchasedItemsSummary.isNotBlank()) {
                appendLine("🛍️ পণ্যের বিবরণ:")
                appendLine(purchasedItemsSummary)
                appendLine("-------------------------")
            }
            if (discount > 0 && subTotal > 0) {
                appendLine("মোট মূল্য (Subtotal): $currency${subTotal.toIntOrNull() ?: subTotal}")
                appendLine("ডিসকাউন্ট / ছাড়: - $currency${discount.toIntOrNull() ?: discount}")
            }
            appendLine("সর্বমোট প্রদেয়: $currency${saleTotal.toIntOrNull() ?: saleTotal}")
            appendLine("জমা / পরিশোধিত: $currency${paidAmount.toIntOrNull() ?: paidAmount}")
            if (todayNewDue > 0 || totalCurrentDue > 0) {
                appendLine("আজকের নতুন বাকি: $currency${todayNewDue.toIntOrNull() ?: todayNewDue}")
                if (previousDue > 0) {
                    appendLine("পূর্বের বাকি ছিল: $currency${previousDue.toIntOrNull() ?: previousDue}")
                }
                appendLine("সর্বমোট বর্তমান বকেয়া: $currency${totalCurrentDue.toIntOrNull() ?: totalCurrentDue}")
            }
            val pmStr = when (paymentMethod) {
                "DUE" -> "বাকি (Credit)"
                "BKASH" -> "bKash (বিকাশ)"
                "NAGAD" -> "Nagad (নগদ)"
                "CASH" -> "নগদ ক্যাশ (Cash)"
                else -> paymentMethod
            }
            appendLine("পেমেন্ট মাধ্যম: $pmStr")
            appendLine("-------------------------")
            if (todayNewDue > 0 || totalCurrentDue > 0) {
                appendLine("অনুগ্রহ করে সুবিধামতো পরিশোধ করুন। ধন্যবাদ!")
            } else {
                appendLine("ধন্যবাদ! আবার আসবেন।")
            }
            appendLine("-------------------------")
            appendLine(SPONSOR_FOOTER)
        }
    }

    /**
     * Builds SMS for direct ledger adjustments (Credit given or Payment received)
     */
    fun buildLedgerTransactionMessage(
        shopName: String,
        shopPhone: String,
        customerName: String,
        type: String, // "GIVEN" (বাকি) or "COLLECTED" (জমা)
        amount: Double,
        note: String,
        previousDue: Double,
        totalCurrentDue: Double,
        currency: String = "৳"
    ): String {
        val isGiven = type == "GIVEN"
        return buildString {
            appendLine("🏪 $shopName")
            appendLine("প্রিয় $customerName,")
            if (isGiven) {
                appendLine("আজকের নতুন বাকি: $currency${amount.toIntOrNull() ?: amount}")
            } else {
                appendLine("আজকের জমা আদায়: $currency${amount.toIntOrNull() ?: amount}")
            }
            if (note.isNotBlank()) {
                appendLine("বিবরণ: $note")
            }
            appendLine("-------------------------")
            if (previousDue < -0.01) {
                appendLine("পূর্বের অগ্রিম জমা ছিল: $currency${(-previousDue).toIntOrNull() ?: (-previousDue)}")
            } else {
                appendLine("পূর্বের বাকি ছিল: $currency${previousDue.toIntOrNull() ?: previousDue}")
            }
            if (totalCurrentDue < -0.01) {
                appendLine("বর্তমান জমা / অগ্রিম (কাস্টমার পাবেন): $currency${(-totalCurrentDue).toIntOrNull() ?: (-totalCurrentDue)}")
            } else if (totalCurrentDue > 0.01) {
                appendLine("সর্বমোট বর্তমান বকেয়া: $currency${totalCurrentDue.toIntOrNull() ?: totalCurrentDue}")
            } else {
                appendLine("বর্তমান হিসাব: সম্পূর্ণ পরিশোধিত (০)")
            }
            appendLine("-------------------------")
            if (isGiven) {
                appendLine("সময়মতো পরিশোধের অনুরোধ করা হলো। ধন্যবাদ!")
            } else {
                appendLine("টাকা পরিশোধের জন্য আন্তরিক ধন্যবাদ!")
            }
            if (shopPhone.isNotBlank()) {
                appendLine("যোগাযোগ: $shopPhone")
            }
            appendLine("-------------------------")
            appendLine(SPONSOR_FOOTER)
        }
    }

    /**
     * Send direct SMS prefilled with customer phone and text message
     */
    fun sendDirectSms(context: Context, phone: String, message: String) {
        try {
            val cleanPhone = phone.replace("[^0-9+]".toRegex(), "")
            val intent = if (cleanPhone.isNotBlank()) {
                Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("smsto:$cleanPhone")
                    putExtra("sms_body", message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            shareFallback(context, message)
        }
    }

    /**
     * Send WhatsApp message with prefilled customer phone and text message
     */
    fun sendWhatsAppMessage(context: Context, phone: String, message: String) {
        try {
            val cleanPhone = phone.replace("[^0-9]".toRegex(), "")
            val formattedPhone = when {
                cleanPhone.startsWith("880") -> cleanPhone
                cleanPhone.startsWith("0") -> "88$cleanPhone"
                cleanPhone.length == 10 && cleanPhone.startsWith("1") -> "880$cleanPhone"
                cleanPhone.isNotBlank() -> "880$cleanPhone"
                else -> ""
            }
            val uri = if (formattedPhone.isNotBlank()) {
                Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(message)}")
            } else {
                Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(message)}")
            }
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            shareFallback(context, message)
        }
    }

    /**
     * Fallback generic share dialog
     */
    fun shareFallback(context: Context, message: String, title: String = "কাস্টমারকে মেসেজ পাঠান") {
        try {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, message)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(shareIntent, title))
        } catch (e: Exception) {
            Toast.makeText(context, "মেসেজ ওপেন করা সম্ভব হয়নি", Toast.LENGTH_SHORT).show()
        }
    }
}
