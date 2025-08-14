package com.example.artbook

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.Image
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.decodeBitmap
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.artbook.databinding.ActivityAddArtBinding
import com.example.artbook.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import java.io.ByteArrayOutputStream
import java.io.IOException

class AddArtActivity : AppCompatActivity() {
    private lateinit var binding:ActivityAddArtBinding
    var selectedBitmap: Bitmap?=null
    private lateinit var activityResultLauncher: ActivityResultLauncher<Intent>
    private lateinit var permissionLauncher: ActivityResultLauncher<String>
    private lateinit var database : SQLiteDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityAddArtBinding.inflate(layoutInflater)
        val view=binding.root
        setContentView(view)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        database=this.openOrCreateDatabase("Arts", MODE_PRIVATE,null)
        val forInfo=intent.getStringExtra("for")

        if(forInfo=="view"){
            binding.save.isVisible=false
            val id=intent.getIntExtra("id",1)

            val cursor=database.rawQuery("SELECT * FROM arts WHERE id = ?",arrayOf(id.toString()))

            val artNameIx=cursor.getColumnIndex("artname")
            val artistnameIx=cursor.getColumnIndex("artistname")
            val yearIx=cursor.getColumnIndex("year")
            val imageIx=cursor.getColumnIndex("image")

           while(cursor.moveToNext()){
               binding.artText.setText(cursor.getString(artNameIx))
               binding.artistText.setText(cursor.getString(artistnameIx))
               binding.yearText.setText(cursor.getString(yearIx))
               val byteArray = cursor.getBlob(imageIx)
               val bitmap = BitmapFactory.decodeByteArray(byteArray,0,byteArray.size)
               binding.imageView.setImageBitmap(bitmap)
           }
           cursor.close()

        }else{
            binding.save.isVisible=true
            binding.artText.setText("")
            binding.artistText.setText("")
            binding.yearText.setText("")
            val selectImageBg = BitmapFactory.decodeResource(applicationContext.resources,R.drawable.select)
            binding.imageView.setImageBitmap(selectImageBg)
        }
        registerLauncher()
    }

    fun selectArt(view: View){
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
           checkPermissionAndRequest(Manifest.permission.READ_MEDIA_IMAGES,view)
        }else{
           checkPermissionAndRequest(Manifest.permission.READ_EXTERNAL_STORAGE,view)
        }
    }

    private fun checkPermissionAndRequest(permissionName:String,view:View){
        if(ContextCompat.checkSelfPermission(this,permissionName) != PackageManager.PERMISSION_GRANTED){
            if(ActivityCompat.shouldShowRequestPermissionRationale(this,permissionName)){
                Snackbar.make(view,"You need to enable gallery permission to add image",Snackbar.LENGTH_INDEFINITE).setAction("Give Permission") {
                    permissionLauncher.launch(permissionName)
                }.show()
            }else{
                permissionLauncher.launch(permissionName)
            }
        }else{
            val intentToGallery=Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            activityResultLauncher.launch(intentToGallery)
        }
    }

    fun registerLauncher(){
        activityResultLauncher=registerForActivityResult(ActivityResultContracts.StartActivityForResult()){result->
            if(result.resultCode == RESULT_OK){
                val intentFromResult=result.data
                if(intentFromResult!=null) {
                    val imageData = intentFromResult.data
                    try {
                        if(Build.VERSION.SDK_INT >= 28){
                            val source=ImageDecoder.createSource(this@AddArtActivity.contentResolver,imageData!!)
                            selectedBitmap=ImageDecoder.decodeBitmap(source)
                            binding.imageView.setImageBitmap(selectedBitmap)
                        }else{
                            val source=MediaStore.Images.Media.getBitmap(this@AddArtActivity.contentResolver,imageData!!)
                            binding.imageView.setImageBitmap(source)
                        }
                    }catch (e:IOException){
                        e.printStackTrace()
                    }
                }
            }
        }

        permissionLauncher=registerForActivityResult(ActivityResultContracts.RequestPermission()){ result ->
            if(result){
                val intentToGallery=Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                activityResultLauncher.launch(intentToGallery)
            }else{
                Toast.makeText(this,"Gallery Permission Needed !",Toast.LENGTH_LONG).show()
            }

        }
    }

    fun save(view:View){
        val artName=binding.artText.text.toString()
        val artistName=binding.artistText.text.toString()
        val year=binding.yearText.text.toString()
        if(selectedBitmap!=null){
            val smallBitmap= makeSmallerBitmap(selectedBitmap!!, 300)
            val outputStream=ByteArrayOutputStream()
            smallBitmap.compress(Bitmap.CompressFormat.PNG,50,outputStream)
            val byteArray=outputStream.toByteArray()

            try {

                database.execSQL("CREATE TABLE IF NOT EXISTS arts(id INTEGER PRIMARY KEY , artname VARCHAR,artistname VARCHAR, year VARCHAR, image BLOB)")
                val sqlString="INSERT INTO arts (artname,artistname,year,image) values (?,?,?,?)"
                val statement=database.compileStatement(sqlString)
                statement.bindString(1,artName)
                statement.bindString(2,artistName)
                statement.bindString(3,year)
                statement.bindBlob(4,byteArray)
                statement.execute()
            }catch (e:Exception){
                e.printStackTrace()
            }

            val intent=Intent(this@AddArtActivity,MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }


    }

    fun makeSmallerBitmap(image: Bitmap, maximumSize : Int) : Bitmap {
        var width = image.width
        var height = image.height

        val bitmapRatio : Double = width.toDouble() / height.toDouble()
        if (bitmapRatio > 1) {
            width = maximumSize
            val scaledHeight = width / bitmapRatio
            height = scaledHeight.toInt()
        } else {
            height = maximumSize
            val scaledWidth = height * bitmapRatio
            width = scaledWidth.toInt()
        }
        return Bitmap.createScaledBitmap(image,width,height,true)
    }
}