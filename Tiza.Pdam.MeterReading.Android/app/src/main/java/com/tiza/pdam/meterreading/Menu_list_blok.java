package com.tiza.pdam.meterreading;

import java.util.List;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import android.app.ActionBar;
import android.app.ListActivity;
import android.app.SearchManager;
import android.app.SearchableInfo;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.drawable.GradientDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.cursoradapter.widget.SimpleCursorAdapter;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.SearchView.OnQueryTextListener;
import android.widget.TextView;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class Menu_list_blok extends AppCompatActivity implements OnQueryTextListener {

    private Db_Helper db;
    private SimpleCursorAdapter adapter;
    private SearchView mSearchView;
    private String currentFilter = "";
    private Cursor cursor;
    private ListView listView;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        //       MenuInflater inflater = getMenuInflater();
        //       inflater.inflate(R.menu.searchview_in_menu, menu);
        //       MenuItem searchItem = menu.findItem(R.id.action_search);
//        mSearchView = (SearchView) searchItem.getActionView();
//        setupSearchView(searchItem);
        return true;
    }

    protected boolean isAlwaysExpanded() {
        return false;
    }

    /*
    private void setupSearchView(MenuItem searchItem) {

        if (isAlwaysExpanded()) {
            mSearchView.setIconifiedByDefault(false);
        } else {
            searchItem.setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_IF_ROOM
                    | MenuItem.SHOW_AS_ACTION_COLLAPSE_ACTION_VIEW);
        }

        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        if (searchManager != null) {
            List<SearchableInfo> searchables = searchManager.getSearchablesInGlobalSearch();

            SearchableInfo info = searchManager.getSearchableInfo(getComponentName());
            for (SearchableInfo inf : searchables) {
                if (inf.getSuggestAuthority() != null
                        && inf.getSuggestAuthority().startsWith("applications")) {
                    info = inf;
                }
            }
            mSearchView.setSearchableInfo(info);
        }

        mSearchView.setOnQueryTextListener(this);
    }
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        try {
            setTheme(R.style.AppTheme);
            super.onCreate(savedInstanceState);
            setContentView(R.layout.layout_list_blok);

            //GradientDrawable bg = (GradientDrawable)getResources().getDrawable(R.drawable.actionbar_gradient);
            //getSupportActionBar().setBackgroundDrawable(bg);
            if (getSupportActionBar() != null) {
                GradientDrawable bg = (GradientDrawable) ContextCompat.getDrawable(this, R.drawable.actionbar_gradient);
                getSupportActionBar().setBackgroundDrawable(bg);
            }

            db = new Db_Helper(this);

            listView = findViewById(android.R.id.list);
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    String xId = ((TextView) view.findViewById(R.id.txtBlok)).getText().toString();
                    showListPelanggan(xId);
                }
            });

        } catch (Exception ex) {
            String s = ex.getMessage();
        }

    }

    @Override
    public void onStart() {
        super.onStart();
        Intent intent = getIntent();
        if (intent != null) {
            String cFilter = intent.getStringExtra("FILTER");
            currentFilter = cFilter;
            showList(cFilter);
        }
    }

    private void showListPelanggan(String blok) {
        try {
            String cFilter = currentFilter;
            cFilter = cFilter + " AND SUBSTR(IDLGN,1,4) = '" + blok + "'";

            Intent intent = new Intent(this, Menu_List_Customer.class);
            intent.putExtra("FILTER", cFilter);
            intent.putExtra("BLOK", blok);
            startActivityForResult(intent, 1);

        } catch (Exception ex) {
            String s = ex.getMessage();
        }

    }

    @SuppressWarnings("deprecation")
    private void showList(final String Filter) {
        new AsyncTask<String, Integer, String[]>() {
            @Override
            protected void onPreExecute() {

            }

            @Override
            protected String[] doInBackground(String... params) {
                String[] val = new String[2];
                try {
                    db.open();
                    cursor = db.getBlokCount(Filter);
                    val[0] = "1";
                    val[1] = "";
                } catch (Exception ex) {
                    val[0] = "0";
                    val[1] = ex.toString();
                }
                return val;

//                return new String[]{""};
            }

            @Override
            protected void onPostExecute(String[] msg) {
                if (msg[0] == "1") {
                    if (cursor.getCount() > 0) {
                        cursor.moveToFirst();
                        int is_read = cursor.getInt(cursor.getColumnIndex("IS_READ"));
                        int is_transfer = cursor.getInt(cursor.getColumnIndex("IS_TRANSFER"));
                        if ((is_read == 0) && (is_transfer == 0)) {
                            Menu_list_blok.this.setTitle(String.valueOf(cursor.getCount()) + " Sebaran Blok Belum Dibaca");
                        } else {
                            if ((is_read == 1) && (is_transfer == 0)) {
                                Menu_list_blok.this.setTitle(String.valueOf(cursor.getCount()) + " Sebaran Blok Sudah Dibaca");
                            } else {
                                Menu_list_blok.this.setTitle(String.valueOf(cursor.getCount()) + " Sebaran Blok Sudah Ditransfer");
                            }
                        }

                        adapter = new SimpleCursorAdapter(Menu_list_blok.this, R.layout.layout_item_blok, cursor, new String[]{"_id", "JUMLAH"}, new int[]{R.id.txtBlok, R.id.txtJumlah}, 0);
                        listView.setAdapter(adapter);
                    } else {
                        Menu_list_blok.this.setTitle("Tidak ada Blok");
                    }
                } else {
                    DialogHelper.ShowDialog("ERROR", msg[1], Menu_list_blok.this);
                }
                db.close();
            }
        }.execute(null, null, null);

//		try{
//			db.open();
//        	Cursor cursor = db.getCustomerList(Filter);
//        	if(cursor.getCount() > 0){
//        		this.setTitle(String.valueOf(cursor.getCount())+" Pelanggan");
//        		adapter = new SimpleCursorAdapter(this, R.layout.layout_item_customer, cursor, new String[] { "_id","NAMA" }, new int[] {R.id.txtIdlgnList, R.id.txtNamaList });
//        		setListAdapter(adapter);
//        	}else{
//        		this.setTitle("Tidak ada pelanggan");
//        	}
//		}catch(Exception ex){
//			DialogHelper.ShowDialog("ERROR", ex.toString(), this);
//		}finally{
//			db.close();
//		}
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        // TODO Auto-generated method stub
        if (newText.length() > 0) {
            showList(currentFilter + " AND (NAMA LIKE '%" + newText + "%' OR IDLGN LIKE '%" + newText + "%')");
        } else {
            showList(currentFilter);
        }
        return false;
    }

}
