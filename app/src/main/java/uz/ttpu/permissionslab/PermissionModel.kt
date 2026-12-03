package uz.ttpu.permissionslab

/** Small model used in Task 1 to understand the two-denial flow. */
class PermissionModel {
    var granted: Boolean = false
        private set
    private var denials = 0

    val rationale: Boolean
        get() = !granted && denials == 1
    val dialogShows: Boolean
        get() = !granted && denials < 2

    fun request(userAllows: Boolean): String {
        if (!dialogShows) return "no dialog, denied immediately"
        if (userAllows) granted = true else denials++
        return "dialog shown, ${if (userAllows) "ALLOW" else "DENY"}"
    }
}

fun main() {
    val permission = PermissionModel()
    println("start: granted=${permission.granted}, rationale=${permission.rationale}, dialogShows=${permission.dialogShows}")
    listOf(false, false, false, true).forEachIndexed { index, allow ->
        val result = permission.request(allow)
        println("request ${index + 1}: $result -> granted=${permission.granted}, rationale=${permission.rationale}, dialogShows=${permission.dialogShows}")
    }
}
