package com.example.clock.fragments;

import android.content.Context;

import com.example.clock.others.State;
import com.example.clock.others.StateHaving;

public abstract class StateChangingPageFragment<TimeObject extends StateHaving> extends CommonPageFragment {
    public StateChangingPageFragment(int pageId) {
        super(pageId);
    }

    @Override
    public void resume() {
        super.resume();

        Context context = requireContext();
        update(context, getTimeObject(context, true), false);
    }

    protected TimeObject getTimeObjectWithChecking(Context context, boolean unlockImmediatelyUponReceipt) {
        TimeObject timeObject = getTimeObject(context, unlockImmediatelyUponReceipt);
        if (timeObject == null) {
            update(context, null, false);
            return null;
        } else if (timeObject.state == State.STOPPED) {
            if (!unlockImmediatelyUponReceipt) unlockTimeObjectLock();
            return null;
        }

        return timeObject;
    }

    protected abstract TimeObject getTimeObject(Context context, boolean unlockImmediatelyUponReceipt);

    protected abstract void unlockTimeObjectLock();

    protected abstract void update(Context context, TimeObject timeObject, boolean animate);
}