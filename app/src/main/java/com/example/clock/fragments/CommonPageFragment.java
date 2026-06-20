package com.example.clock.fragments;

import com.example.clock.utilities.ChangeHandler;

public abstract class CommonPageFragment extends PageFragment {
    private boolean isJustPaused;
    private ChangeHandler changeHandler;

    public CommonPageFragment(int pageId) {
        super(pageId);
    }

    protected void setChangeHandler(ChangeHandler changeHandler) {
        this.changeHandler = changeHandler;
        this.changeHandler.observeChange();
    }

    @Override
    public void resume() {
        if (isJustPaused) isJustPaused = false;
        changeHandler.observeChange();
    }

    @Override
    public void pause() {
        isJustPaused = true;
        changeHandler.removeChangeObserver();
    }

    @Override
    public void onDetach() {
        if (!isJustPaused) pause();
        super.onDetach();
    }
}