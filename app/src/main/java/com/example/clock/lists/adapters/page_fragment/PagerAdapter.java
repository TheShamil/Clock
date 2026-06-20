package com.example.clock.lists.adapters.page_fragment;

import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.clock.fragments.PageFragment;

public class PagerAdapter extends FragmentStateAdapter {
    public final PageFragment[] pageFragments;

    public PagerAdapter(FragmentActivity fragmentActivity, PageFragment[] pageFragments) {
        super(fragmentActivity);
        this.pageFragments = pageFragments;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return pageFragments[position];
    }

    @Override
    public int getItemCount() {
        return pageFragments.length;
    }

    @Override
    public long getItemId(int position) {
        return pageFragments[position].PAGE_ID;
    }

    @Override
    public boolean containsItem(long itemId) {
        for (PageFragment pageFragment : pageFragments) if (pageFragment.PAGE_ID == itemId) return true;
        return false;
    }

    public void replace(int replaceableFragmentPosition, PageFragment newFragment) {
        pageFragments[replaceableFragmentPosition] = newFragment;
        new Handler().post(() -> notifyItemChanged(replaceableFragmentPosition));
    }
}