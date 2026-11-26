package com.mrh.unisign.app

const val LOGIN_ROUTE = "login"
const val HOME_ROUTE = "home"
const val COURSE_ID_ARG = "courseId"
const val COURSE_NAME_ARG = "courseName"
const val COURSE_DETAIL_ROUTE = "courseDetail"
const val COURSE_DETAIL_ROUTE_WITH_ARG = "$COURSE_DETAIL_ROUTE/{$COURSE_ID_ARG}/{$COURSE_NAME_ARG}"
const val LOG_OUT_ROUTE = "logout"

val destinationList = listOf(
    Home(), LogOut()
)

interface AppDestinations {
    val route: String
    val label: Int
    val icon: Int
}

class Home(
    override val route: String = HOME_ROUTE,
    override val label: Int = R.string.home,
    override val icon: Int = R.drawable.list_checks,
) : AppDestinations

class Course(
    override val route: String = "",
    override val label: Int = R.string.course,
    override val icon: Int = R.drawable.book_open_text,
) : AppDestinations

class CourseRegistration(
    override val route: String = "",
    override val label: Int = R.string.course_registration,
    override val icon: Int = R.drawable.list_checks,
) : AppDestinations

class LogOut(
    override val route: String = LOG_OUT_ROUTE,
    override val label: Int = R.string.logout,
    override val icon: Int = R.drawable.log_out,
) : AppDestinations