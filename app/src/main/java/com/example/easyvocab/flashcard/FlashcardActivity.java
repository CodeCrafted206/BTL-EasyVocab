package com.example.easyvocab.flashcard;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.NavigationHelper;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.deck.DeckListActivity;
import com.example.easyvocab.model.Flashcard;
import java.util.List;

public class FlashcardActivity extends BaseActivity {
    private DatabaseHelper db; private List<Flashcard> cards; private int position; private boolean back;
    private TextView word, meaning, pronunciation, example, progress, status;
    @Override protected void onCreate(Bundle state) { super.onCreate(state); showScreen(R.layout.activity_flashcard); db=new DatabaseHelper(this);
        long id=getIntent().getLongExtra(DeckListActivity.EXTRA_DECK_ID,-1); cards=db.getFlashcardsByDeck(id);
        if(id<0||cards.isEmpty()){Toast.makeText(this,"Bộ từ chưa có từ vựng để học.",Toast.LENGTH_SHORT).show();finish();return;}
        position=state==null?0:state.getInt("position",0); back=state!=null&&state.getBoolean("back",false);
        word=findViewById(R.id.tvFlashcardWord); meaning=findViewById(R.id.tvFlashcardMeaning); pronunciation=findViewById(R.id.tvFlashcardPronunciation); example=findViewById(R.id.tvFlashcardExample); progress=findViewById(R.id.tvFlashcardProgress); status=findViewById(R.id.tvFlashcardStatus);
        setupHeader("Học Flashcard","Ôn tập từ vựng",true); NavigationHelper.bind(this,"study");
        findViewById(R.id.cardFlashcard).setOnClickListener(v->{back=!back; render();}); findViewById(R.id.btnPrevious).setOnClickListener(v->{if(position>0){position--;back=false;render();}}); findViewById(R.id.btnNext).setOnClickListener(v->{if(position<cards.size()-1){position++;back=false;render();}});
        findViewById(R.id.btnLearned).setOnClickListener(v->{db.updateFlashcardLearned(cards.get(position).getId(),true);cards.get(position).setLearned(true);render();}); findViewById(R.id.btnNotLearned).setOnClickListener(v->{db.updateFlashcardLearned(cards.get(position).getId(),false);cards.get(position).setLearned(false);render();}); render(); }
    private void render(){Flashcard c=cards.get(position); word.setText(c.getEnglishWord()); meaning.setText(c.getVietnameseMeaning()); pronunciation.setText(c.getPronunciation()); example.setText(c.getExample()); meaning.setVisibility(back?View.VISIBLE:View.GONE);pronunciation.setVisibility(back&&notEmpty(c.getPronunciation())?View.VISIBLE:View.GONE);example.setVisibility(back&&notEmpty(c.getExample())?View.VISIBLE:View.GONE);progress.setText((position+1)+" / "+cards.size());status.setText(c.isLearned()?"✓ Đã thuộc":"○ Chưa thuộc");status.setTextColor(getColor(c.isLearned()?R.color.green_text:R.color.orange_text));findViewById(R.id.btnPrevious).setEnabled(position>0);findViewById(R.id.btnNext).setEnabled(position<cards.size()-1);}
    private boolean notEmpty(String s){return s!=null&&!s.trim().isEmpty();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("position",position);out.putBoolean("back",back);}
}