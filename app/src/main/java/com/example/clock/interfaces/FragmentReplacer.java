package com.example.clock.interfaces;

import com.example.clock.fragments.PageFragment;

public interface FragmentReplacer {
    void replace(int replaceableFragmentId, PageFragment newPageFragment);
}