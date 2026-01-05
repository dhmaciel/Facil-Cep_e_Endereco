package com.example.worlo.cep_mvp.main.main_mvp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import com.example.worlo.cep_mvp.BuildConfig;
import com.example.worlo.cep_mvp.R;
import com.example.worlo.cep_mvp.main.adapter.ViewPagerAdapter;
import com.example.worlo.cep_mvp.main.cep_mvp.CepFragment;
import com.example.worlo.cep_mvp.main.endereco_mvp.EnderecoFragment;
import com.example.worlo.cep_mvp.main.injection.ProvidesComponent;
import com.example.worlo.cep_mvp.main.util.StateMaintainer;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.google.android.material.tabs.TabLayout;

import butterknife.BindView;
import butterknife.ButterKnife;

//http://www.androidhive.info/2015/09/android-material-design-working-with-tabs/
public class MainActivity extends AppCompatActivity {// implements MainMVP.RequiredViewOps{

    @BindView(R.id.toolbar)
    public Toolbar toolbar;

    @BindView(R.id.tabs)
    public TabLayout tabLayout;

    @BindView(R.id.viewpager)
    public ViewPager viewPager;

    @BindView(R.id.ad_container)
    public FrameLayout adContainer;

    protected final String TAG = getClass().getSimpleName();

    private ViewPagerAdapter adapter;
    private NativeAd nativeAd;
    private boolean isKeyboardVisible = false;
    private int adContainerOriginalVisibility = View.GONE;

    // Responsável por manter estado dos objetos inscritos
    // durante mudanças de configuração
    private final StateMaintainer mStateMaintainer =
            new StateMaintainer(this.getFragmentManager(), TAG);

    //http://stackoverflow.com/questions/39100105/need-context-in-model-in-mvp
    // De acordo com esse artigo quem deve criar o Model juntamente com o context é a activity

    // Operações no Presenter
    private MainMVP.PresenterOps mPresenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ProvidesComponent.initDagger(this);
        //startMVPOps();
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);

        setSupportActionBar(toolbar);

        setupViewPager(viewPager);
        tabLayout.setupWithViewPager(viewPager);

        // Initialize AdMob and load native ad
        initializeAdMob();

        // Setup keyboard visibility listener
        setupKeyboardListener();
    }

    /**
     * Inicializa os objetos relevantes para o MVP.
     * Cria uma instância do Presenter, salva o presenter
     * no {@link StateMaintainer} e informa à instância do
     * presenter que objeto foi criado.
     *
     * @param view Operações no View exigidas pelo Presenter
     */
    private void initialize(MainMVP.RequiredViewOps view)
            throws InstantiationException, IllegalAccessException {
        mPresenter = new MainPresenter(view);
        mStateMaintainer.put(MainMVP.PresenterOps.class.getSimpleName(), mPresenter);
    }

    /**
     * Recupera o presenter e informa à instância que houve uma mudança
     * de configuração no View.
     * Caso o presenter tenha sido perdido, uma nova instância é criada
     */
    private void reinitialize(MainMVP.RequiredViewOps view)
            throws InstantiationException, IllegalAccessException {
        mPresenter = mStateMaintainer.get(MainMVP.PresenterOps.class.getSimpleName());

        if (mPresenter == null) {
            Log.w(TAG, "recriando o Presenter");
            initialize(view);
        } else {
            mPresenter.onConfigurationChanged(view);
        }
    }

    private void setupViewPager(ViewPager viewPager) {
        adapter = new ViewPagerAdapter(getSupportFragmentManager());
        adapter.addFragment(new CepFragment(), getString(R.string.fragment_title_cep));
        adapter.addFragment(new EnderecoFragment(), getString(R.string.fragment_title_endereco));
        viewPager.setAdapter(adapter);
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        // Destroy the native ad to prevent memory leaks
        if (nativeAd != null) {
            nativeAd.destroy();
        }
        super.onDestroy();
    }

    /**
     * Initialize AdMob and load native ad
     */
    private void initializeAdMob() {
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
                Log.d(TAG, "AdMob initialized successfully");
                // Load native ad after initialization
                loadNativeAd();
            }
        });

        Log.d(TAG, "Using AdMob App ID: " + BuildConfig.ADMOB_APP_ID);
        Log.d(TAG, "Using Native Ad Unit ID: " + BuildConfig.NATIVE_AD_UNIT_ID);
    }

    /**
     * Loads a native ad from AdMob
     */
    private void loadNativeAd() {
        AdLoader.Builder builder = new AdLoader.Builder(this, BuildConfig.NATIVE_AD_UNIT_ID);

        builder.forNativeAd(nativeAd -> {
            // Store the ad for cleanup
            if (this.nativeAd != null) {
                this.nativeAd.destroy();
            }
            this.nativeAd = nativeAd;

            // Inflate the native ad layout
            NativeAdView adView = (NativeAdView) getLayoutInflater()
                    .inflate(R.layout.ad_unified_native, null);

            // Populate the native ad view
            populateNativeAdView(nativeAd, adView);

            // Add the ad view to the container and make it visible
            adContainer.removeAllViews();
            adContainer.addView(adView);
            adContainer.setVisibility(View.VISIBLE);
        });

        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.e(TAG, "Failed to load native ad: " + loadAdError.getMessage());
                // Keep ad container hidden on failure
                adContainer.setVisibility(View.GONE);
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Log.d(TAG, "Native ad loaded successfully");
            }
        }).build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    /**
     * Populates the native ad view with ad assets
     */
    private void populateNativeAdView(NativeAd nativeAd, NativeAdView adView) {
        // Set the media view
        adView.setMediaView((com.google.android.gms.ads.nativead.MediaView) adView.findViewById(R.id.ad_media));

        // Set other ad assets
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));

        // Populate the views with ad data
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());

        if (nativeAd.getBody() != null) {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        } else {
            adView.getBodyView().setVisibility(View.INVISIBLE);
        }

        if (nativeAd.getCallToAction() != null) {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        } else {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        }

        if (nativeAd.getIcon() != null) {
            ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        } else {
            adView.getIconView().setVisibility(View.GONE);
        }

        if (nativeAd.getStarRating() != null && nativeAd.getStarRating() > 0) {
            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        } else {
            adView.getStarRatingView().setVisibility(View.GONE);
        }

        if (nativeAd.getAdvertiser() != null) {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(View.VISIBLE);
        } else {
            adView.getAdvertiserView().setVisibility(View.GONE);
        }

        // Register the native ad with the view
        adView.setNativeAd(nativeAd);
    }

    /**
     * Setup keyboard visibility listener to hide/show native ad
     */
    private void setupKeyboardListener() {
        final View rootView = findViewById(android.R.id.content);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                android.graphics.Rect r = new android.graphics.Rect();
                rootView.getWindowVisibleDisplayFrame(r);
                int screenHeight = rootView.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                // If more than 15% of the screen is covered, keyboard is visible
                if (keypadHeight > screenHeight * 0.15) {
                    if (!isKeyboardVisible) {
                        isKeyboardVisible = true;
                        onKeyboardVisibilityChanged(true);
                    }
                } else {
                    if (isKeyboardVisible) {
                        isKeyboardVisible = false;
                        onKeyboardVisibilityChanged(false);
                    }
                }
            }
        });
    }

    /**
     * Called when keyboard visibility changes
     *
     * @param visible true if keyboard is visible, false otherwise
     */
    private void onKeyboardVisibilityChanged(boolean visible) {
        if (visible) {
            // Hide native ad when keyboard is visible
            if (adContainer.getVisibility() == View.VISIBLE) {
                adContainerOriginalVisibility = View.VISIBLE;
                adContainer.setVisibility(View.GONE);
            }
            Log.d(TAG, "Keyboard visible - hiding native ad");
        } else {
            // Show native ad when keyboard is hidden (only if it was visible before)
            if (adContainerOriginalVisibility == View.VISIBLE) {
                adContainer.setVisibility(View.VISIBLE);
            }
            Log.d(TAG, "Keyboard hidden - showing native ad");
        }
    }

/*    @OnClick(R.id.float_btn_pesquisar)
    public void onFloatBtnPesquisarClicked() {
        int currentItem = viewPager.getCurrentItem();
        Fragment visibleFragment = adapter.getItem(currentItem);

        if (visibleFragment instanceof CepFragment) {
            CepFragment cepFragment = (CepFragment) visibleFragment;
            mPresenter.realizarPesquisaCep(cepFragment.edtNumCep.getText().toString());
        } else if (visibleFragment instanceof EnderecoFragment) {
            EnderecoFragment enderecoFragment = (EnderecoFragment) visibleFragment;
            mPresenter.realizarPesquisaEndereco(enderecoFragment.ufSelecionado,
                    enderecoFragment.edtCidade.getText().toString(),
                    enderecoFragment.edtLogradouro.getText().toString());
        }
    }*/

       /* if(radioCep.isChecked()){
            mPresenter.realizarPesquisaCep(edtNumCep.getText().toString());
        }else{
            mPresenter.realizarPesquisaEndereco(ufSelecionado, edtCidade.getText().toString(),
                    edtLogradouro.getText().toString());
        }*/

/*    public void chamarDetalhesActivity(ArrayList<ResultadoPesquisa> resultadoPesquisaList){
        Intent intent = new Intent(MainActivity.this, DetalhesActivity.class);
        intent.putExtra(ResultadoPesquisa.NAME_RESULTADO_PESQUISA, resultadoPesquisaList);
        startActivity(intent);
    }

    @Override
    public void showToast(int resourceMsg) {
        Toast.makeText(this, getString(resourceMsg), Toast.LENGTH_LONG).show();
    }

    @Override
    public void showAlert(String msg) {

    }*/
}
