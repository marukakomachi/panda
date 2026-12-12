package jp.maruka.komachi.entry;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.EntryInfoDao;
import jp.maruka.komachi.db.access.LocationInfoDao;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.LocationInfo;

public class LocationListActivity extends EntryListActivity {

    @Override
    EntryInfoDao getEntryInfoDao() {
        return new LocationInfoDao(LocationListActivity.this);
    }

    @Override
    Integer getContentLayoutId() {
        return R.layout.locationlist;
    }

    @Override
    public EntryListAdapter getListAdapter() {
        return new LocationListAdapter(getApplicationContext(), entryList);
    }

    /**
     * 入力情報を収集
     *
     * @return
     */
    @Override
    EntryInfo collectEntryInfo() {
        LocationInfo retInfo = new LocationInfo();

        // UID
        if (selectedId >= 0) {
            retInfo.setId(selectedId);
        }
        // 名前
        retInfo.setName(nameText.getText().toString());

        return retInfo;
    }
}
