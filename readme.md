# ChangeCarrierName
LSposed plugin to change the carrier name displayed on RedMagic lockscreen.

> I made this plugin because my phone provider decided to change their carrier name to an advertising slogan and it was permanently stuck on my home screen with no way to change or disable it. It really ticked me off so I made this plugin to change the text. I will be switching carriers at the next possible opportunity and will not be looking back. Do not let companies use you for their experiments.

We modify:
Process: `com.android.systemui`
Method:  `android.widget.TextView.setText(CharSequence)`

We also only modify this for callers `com.zte.feature.custom.StatusBarCarrierText` or `com.android.keyguard.CarrierText` but this could be expanded upon to support other devices.
