package com.home.app.core.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    
    // Electricity Bill feature
    data object BillList : Screen("billList") // Month list
    
    data object MonthDashboard : Screen("monthDashboard/{monthId}") {
        fun createRoute(monthId: String): String {
            return "monthDashboard/${Uri.encode(monthId)}"
        }
    }
    
    data object CameraCapture : Screen("cameraCapture/{monthId}/{houseId}") {
        fun createRoute(monthId: String, houseId: String): String {
            return "cameraCapture/${Uri.encode(monthId)}/${Uri.encode(houseId)}"
        }
    }
    
    data object BillReview : Screen("billReview/{monthId}/{houseId}/{photoUri}") {
        fun createRoute(monthId: String, houseId: String, photoUri: String): String {
            return "billReview/${Uri.encode(monthId)}/${Uri.encode(houseId)}/${Uri.encode(photoUri)}"
        }
    }
    
    data object BillDetail : Screen("billDetail/{billId}") {
        fun createRoute(billId: String): String {
            return "billDetail/$billId"
        }
    }

    // Grocery feature
    data object GroceryList : Screen("groceryList")
    
    data object GroceryDetail : Screen("groceryDetail/{listId}") {
        fun createRoute(listId: String): String {
            return "groceryDetail/${Uri.encode(listId)}"
        }
    }

    // Documents feature
    data object DocumentCategories : Screen("documentCategories")
    
    data object DocumentList : Screen("documentList/{personName}") {
        fun createRoute(personName: String): String {
            return "documentList/${Uri.encode(personName)}"
        }
    }
    
    data object DocumentDetail : Screen("documentDetail/{documentId}") {
        fun createRoute(documentId: String): String {
            return "documentDetail/${Uri.encode(documentId)}"
        }
    }
    
    data object AddEditDocument : Screen("addEditDocument/{personName}?docId={docId}") {
        fun createRoute(personName: String, docId: String? = null): String {
            return if (docId != null) {
                "addEditDocument/${Uri.encode(personName)}?docId=${Uri.encode(docId)}"
            } else {
                "addEditDocument/${Uri.encode(personName)}"
            }
        }
    }

    // Reminders feature
    data object ReminderList : Screen("reminderList")
    data object AddEditReminder : Screen("addEditReminder?reminderId={reminderId}") {
        fun createRoute(reminderId: String? = null): String {
            return if (reminderId != null) {
                "addEditReminder?reminderId=${Uri.encode(reminderId)}"
            } else {
                "addEditReminder"
            }
        }
    }
}
