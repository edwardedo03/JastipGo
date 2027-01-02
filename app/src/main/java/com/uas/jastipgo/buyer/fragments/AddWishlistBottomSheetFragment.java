package com.uas.jastipgo.buyer.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.uas.jastipgo.R;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;
import java.io.IOException;

public class AddWishlistBottomSheetFragment extends BottomSheetDialogFragment {
    public static final String RESULT_KEY="wishlist_created";
    private Uri selectedPhoto;
    private TextView photoButton;
    private final ActivityResultLauncher<String> picker=registerForActivityResult(new ActivityResultContracts.GetContent(),uri->{if(uri!=null){selectedPhoto=uri;if(photoButton!=null)photoButton.setText("Foto produk dipilih · ketuk untuk ganti");}});
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle state){return inflater.inflate(R.layout.bottom_sheet_add_wishlist,container,false);}
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle state){
        EditText name=view.findViewById(R.id.editWishlistProductName); Spinner country=view.findViewById(R.id.spinnerWishlistCountry);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(requireContext(),android.R.layout.simple_spinner_item,CurrencyUtils.COUNTRIES);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);country.setAdapter(adapter);
        photoButton=view.findViewById(R.id.buttonWishlistChoosePhoto);photoButton.setOnClickListener(v->picker.launch("image/*"));
        view.findViewById(R.id.buttonWishlistSubmit).setOnClickListener(v->{String product=name.getText().toString().trim();if(product.isEmpty()){name.setError("Nama produk wajib diisi");return;}
            String imagePath=null;try{if(selectedPhoto!=null)imagePath=LocalImageStorage.copy(requireContext(),selectedPhoto,"wishlist_images");
                long id=new WishlistRepository(requireContext()).createWishlist(new SessionManager(requireContext()).getUserId(),product,String.valueOf(country.getSelectedItem()),null,imagePath);
                Bundle result=new Bundle();result.putLong("wishlist_id",id);getParentFragmentManager().setFragmentResult(RESULT_KEY,result);Toast.makeText(requireContext(),"Wishlist berhasil ditambahkan",Toast.LENGTH_SHORT).show();dismiss();
            }catch(Exception e){if(imagePath!=null)LocalImageStorage.delete(requireContext(),imagePath);Toast.makeText(requireContext(),e.getMessage()==null?"Wishlist gagal disimpan":e.getMessage(),Toast.LENGTH_LONG).show();}
        });
    }
}
