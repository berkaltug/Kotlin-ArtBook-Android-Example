package com.example.artbook

import android.content.Intent
import android.os.Bundle
import android.view.Display.Mode
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.artbook.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding:ActivityMainBinding
    private lateinit var artList: ArrayList<Art>
    private lateinit var artListAdapter:ArtListAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()
        binding=ActivityMainBinding.inflate(layoutInflater)
        val view=binding.root
        setContentView(view)

        artList=ArrayList<Art>()
        artListAdapter=ArtListAdapter(artList)
        binding.recyclerView.layoutManager=LinearLayoutManager(this)
        binding.recyclerView.adapter=artListAdapter

        try {
            val database=this.openOrCreateDatabase("Arts", MODE_PRIVATE,null)
            val cursor=database.rawQuery("SELECT * FROM arts",null)
            val artNameIdx=cursor.getColumnIndex("artname")
            val idIx=cursor.getColumnIndex("id")
            while(cursor.moveToNext()){
                val name=cursor.getString(artNameIdx)
                val id=cursor.getInt(idIx)
                val art=Art(id,name)
                artList.add(art)
            }
            artListAdapter.notifyDataSetChanged()
            cursor.close()
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.art_menu,menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if(item.itemId==R.id.add_art_item){
            val intent = Intent(this,AddArtActivity::class.java)
            intent.putExtra("for","add")
            startActivity(intent)
        }
        return super.onOptionsItemSelected(item)
    }
}