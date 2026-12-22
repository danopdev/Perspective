
package com.dan.perspective

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KVisibility
import kotlin.reflect.full.createType
import kotlin.reflect.full.declaredMemberProperties

/**
Settings: all public var fields will be saved
 */
class Settings(activity: Activity) {

    private val preferences = activity.getPreferences(Context.MODE_PRIVATE)

    companion object {
        const val DEFAULT_NAME = "output"
    }

    var jpegQuality = 95
    var hapticFeedback = true
    var prevLeftTopX = -1f
    var prevLeftTopY = -1f
    var prevRightTopX = -1f
    var prevRightTopY = -1f
    var prevRightBottomX = -1f
    var prevRightBottomY = -1f
    var prevLeftBottomX = -1f
    var prevLeftBottomY = -1f
    var prevWidth = 0
    var prevHeight = 0
    var autoDetectOnOpen = false

    init {
        loadProperties()
    }

    private fun forEachSettingProperty( listener: (KMutableProperty<*>)->Unit ) {
        for( member in this::class.declaredMemberProperties ) {
            if (member.visibility == KVisibility.PUBLIC && member is KMutableProperty<*>) {
                listener.invoke(member)
            }
        }
    }

    private fun loadProperties() {
        forEachSettingProperty { property ->
            when( property.returnType ) {
                Boolean::class.createType() -> property.setter.call( this, preferences.getBoolean( property.name, property.getter.call(this) as Boolean ) )
                Int::class.createType() -> property.setter.call( this, preferences.getInt( property.name, property.getter.call(this) as Int ) )
                Long::class.createType() -> property.setter.call( this, preferences.getLong( property.name, property.getter.call(this) as Long ) )
                Float::class.createType() -> property.setter.call( this, preferences.getFloat( property.name, property.getter.call(this) as Float ) )
                String::class.createType() -> property.setter.call( this, preferences.getString( property.name, property.getter.call(this) as String ) )
            }
        }
    }

    fun saveProperties() {
        val editor = preferences.edit()

        forEachSettingProperty { property ->
            when( property.returnType ) {
                Boolean::class.createType() -> editor.putBoolean( property.name, property.getter.call(this) as Boolean )
                Int::class.createType() -> editor.putInt( property.name, property.getter.call(this) as Int )
                Long::class.createType() -> editor.putLong( property.name, property.getter.call(this) as Long )
                Float::class.createType() -> editor.putFloat( property.name, property.getter.call(this) as Float )
                String::class.createType() -> editor.putString( property.name, property.getter.call(this) as String )
            }
        }

        editor.apply()
    }

    fun savePerspective(points: PerspectivePoints, width: Int, height: Int) {
        prevWidth = width
        prevHeight = height
        prevLeftTopX = points.pointLeftTop.x
        prevLeftTopY = points.pointLeftTop.y
        prevRightTopX = points.pointRightTop.x
        prevRightTopY = points.pointRightTop.y
        prevLeftBottomX = points.pointLeftBottom.x
        prevLeftBottomY = points.pointLeftBottom.y
        prevRightBottomX = points.pointRightBottom.x
        prevRightBottomY = points.pointRightBottom.y
        preferences.edit()
            .putInt("prevWidth", prevWidth)
            .putInt("prevHeight", prevHeight)
            .putFloat("prevLeftTopX", prevLeftTopX)
            .putFloat("prevLeftTopY", prevLeftTopY)
            .putFloat("prevRightTopX", prevRightTopX)
            .putFloat("prevRightTopY", prevRightTopY)
            .putFloat("prevLeftBottomX", prevLeftBottomX)
            .putFloat("prevLeftBottomY", prevLeftBottomY)
            .putFloat("prevRightBottomX", prevRightBottomX)
            .putFloat("prevRightBottomY", prevRightBottomY)
            .apply()
    }

    fun reloadPerspective() {
        prevWidth = preferences.getInt("prevWidth", 0)
        prevHeight = preferences.getInt("prevHeight", 0)
        prevLeftTopX = preferences.getFloat("prevLeftTopX", -1f)
        prevLeftTopY = preferences.getFloat("prevLeftTopY", -1f)
        prevRightTopX = preferences.getFloat("prevRightTopX", -1f)
        prevRightTopY = preferences.getFloat("prevRightTopY", -1f)
        prevLeftBottomX = preferences.getFloat("prevLeftBottomX", -1f)
        prevLeftBottomY = preferences.getFloat("prevLeftBottomY", -1f)
        prevRightBottomX = preferences.getFloat("prevRightBottomX", -1f)
        prevRightBottomY = preferences.getFloat("prevRightBottomY", -1f)
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        preferences.registerOnSharedPreferenceChangeListener(listener)

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        preferences.unregisterOnSharedPreferenceChangeListener(listener)
}
