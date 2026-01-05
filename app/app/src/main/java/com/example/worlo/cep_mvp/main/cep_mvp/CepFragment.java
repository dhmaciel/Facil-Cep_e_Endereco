package com.example.worlo.cep_mvp.main.cep_mvp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import com.example.worlo.cep_mvp.R;
import com.example.worlo.cep_mvp.main.detalhes_mvp.DetalhesActivity;
import com.example.worlo.cep_mvp.main.main_mvp.MainMVP;
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa;
import com.example.worlo.cep_mvp.main.util.Mask;
import com.example.worlo.cep_mvp.main.util.StateMaintainer;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class CepFragment extends Fragment implements CepMVP.RequiredViewOps {
// ... existing code ...
