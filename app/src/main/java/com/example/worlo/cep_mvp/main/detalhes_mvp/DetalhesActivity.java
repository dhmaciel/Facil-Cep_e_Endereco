package com.example.worlo.cep_mvp.main.detalhes_mvp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.worlo.cep_mvp.BuildConfig;
import com.example.worlo.cep_mvp.R;
import com.example.worlo.cep_mvp.main.adapter.DetalhesAdapter;
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa;
import com.example.worlo.cep_mvp.main.util.StateMaintainer;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class DetalhesActivity extends AppCompatActivity implements DetalhesMVP.RequiredViewOps {

    protected final String TAG = getClass().getSimpleName();
    private DetalhesMVP.PresenterOps detalhesPresenter;

    // Responsável por manter estado dos objetos inscritos
    // durante mudanças de configuração
    private final StateMaintainer mStateMaintainer =
            new StateMaintainer(this.getFragmentManager(), TAG);

    @BindView(R.id.toolbar)
    public Toolbar toolbar;

    @BindView(R.id.recycler_view_detalhes)
    RecyclerView recyclerViewDetalhes;

    @BindView(R.id.adView)
    AdView adView;

    private DetalhesAdapter detalhesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes);

        ButterKnife.bind(this);

        // Set up the custom toolbar
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(R.string.resultado_name);
            }
        }

        // Initialize Mobile Ads SDK
        MobileAds.initialize(this, initializationStatus -> {
            Log.d(TAG, "AdMob SDK initialized");
        });

        startMVPOps();

        detalhesPresenter.inicializarActivity(getIntent().getExtras());

        // Load banner ad
        loadBannerAd();
    }

    /**
     * Inicia e reinicia o Presenter. Este método precisa ser chamado
     * após {@link android.app.Activity#onCreate(Bundle)}
     */
    public void startMVPOps() {
        try {
            if (mStateMaintainer.firstTimeIn()) {
                Log.d(TAG, "onCreate() chamado pela primeira vez");
                initialize(this);
            } else {
                Log.d(TAG, "onCreate() chamado mais de uma vez");
                reinitialize(this);
            }
        } catch (InstantiationException e) {
            Log.d(TAG, "onCreate() " + e);
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            Log.d(TAG, "onCreate() " + e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Inicializa os objetos relevantes para o MVP.
     * Cria uma instância do Presenter, salva o presenter
     * no {@link StateMaintainer} e informa à instância do
     * presenter que objeto foi criado.
     *
     * @param view Operações no View exigidas pelo Presenter
     */
    private void initialize(DetalhesMVP.RequiredViewOps view)
            throws InstantiationException, IllegalAccessException {
        detalhesPresenter = new DetalhesPresenter(view);
        mStateMaintainer.put(DetalhesMVP.PresenterOps.class.getSimpleName(), detalhesPresenter);
    }

    /**
     * Recupera o presenter e informa à instância que houve uma mudança
     * de configuração no View.
     * Caso o presenter tenha sido perdido, uma nova instância é criada
     */
    private void reinitialize(DetalhesMVP.RequiredViewOps view)
            throws InstantiationException, IllegalAccessException {
        detalhesPresenter = mStateMaintainer.get(DetalhesMVP.PresenterOps.class.getSimpleName());

        if (detalhesPresenter == null) {
            Log.w(TAG, "recriando o Presenter");
            initialize(view);
        } else {
            detalhesPresenter.onConfigurationChanged(view);
        }
    }

    @Override
    public void setupRecycler(ArrayList<ResultadoPesquisa> resultadoPesquisaList) {
        // Configurando o gerenciador de layout para ser uma lista.
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerViewDetalhes.setLayoutManager(layoutManager);

        // Adiciona o adapter que irá anexar os objetos à lista.
        // Está sendo criado com lista vazia, pois será preenchida posteriormente.
        detalhesAdapter = new DetalhesAdapter(resultadoPesquisaList);
        recyclerViewDetalhes.setAdapter(detalhesAdapter);

        // Configurando um dividr entre linhas, para uma melhor visualização.
        recyclerViewDetalhes.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
    }

    @Override
    public void showToast(int resourceMsg) {
        Toast.makeText(this, getString(resourceMsg), Toast.LENGTH_LONG).show();
    }

    /**
     * Loads a banner ad from AdMob
     */
    private void loadBannerAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
        Log.d(TAG, "Banner ad loaded");
        Log.d(TAG, "Using Banner Ad Unit ID: " + BuildConfig.BANNER_AD_UNIT_ID);
    }

    @Override
    protected void onPause() {
        if (adView != null) {
            adView.pause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adView != null) {
            adView.resume();
        }
    }

    @Override
    protected void onDestroy() {
        // Destroy the banner ad to prevent memory leaks
        if (adView != null) {
            adView.destroy();
        }
        super.onDestroy();
    }
}
