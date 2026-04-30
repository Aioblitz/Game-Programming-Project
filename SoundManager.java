import javax.sound.sampled.AudioInputStream;		// for playing sound clips
import javax.sound.sampled.*;
import java.io.*;
import java.util.HashMap;				// for storing sound clips

public class SoundManager {				// a Singleton class
	HashMap<String, Clip> clips;

	private static SoundManager instance = null;	// keeps track of Singleton instance

	private float volume;

	private SoundManager () {
		clips = new HashMap<String, Clip>();

		Clip clip = loadClip("Assets/sound/Coin Pickup.wav");
		clips.put("coin", clip);

		clip = loadClip("Assets/sound/Monster Bite.wav");
		clips.put("bite", clip);

		clip = loadClip("Assets/sound/Player Jump.wav");
		clips.put("jump", clip);

		volume = 0.1f;
		setVolume(volume);
	}


	public static SoundManager getInstance() {	// class method to retrieve instance of Singleton
		if (instance == null)
			instance = new SoundManager();
		
		return instance;
	}		


    	public Clip loadClip (String fileName) {	// gets clip from the specified file
 		AudioInputStream audioIn;
		Clip clip = null;

		try {
    			File file = new File(fileName);
    			audioIn = AudioSystem.getAudioInputStream(file.toURI().toURL()); 
    			clip = AudioSystem.getClip();
    			clip.open(audioIn);
		}
		catch (Exception e) {
 			System.out.println ("Error opening sound files: " + e);
		}
    		return clip;
    	}


	public Clip getClip (String title) {

		return clips.get(title);
	}


    	public void playClip(String title, boolean looping) {
		Clip clip = getClip(title);
		if (clip != null) {
			applyVolume(clip);
			clip.setFramePosition(0);
			if (looping)
				clip.loop(Clip.LOOP_CONTINUOUSLY);
			else
				clip.start();
		}
    	}


    	public void stopClip(String title) {
		Clip clip = getClip(title);
		if (clip != null) {
			clip.stop();
		}
    	}


	public void setVolume(float volume) {
		this.volume = Math.max(0.0f, Math.min(volume, 1.0f));

		for (Clip clip : clips.values()) {
			applyVolume(clip);
		}
	}


	private void applyVolume(Clip clip) {
		if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
			return;
		}

		FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
		float gain;

		if (volume <= 0.0f) {
			gain = gainControl.getMinimum();
		}
		else {
			gain = 20.0f * (float) Math.log10(volume);
			gain = Math.max(gainControl.getMinimum(), Math.min(gain, gainControl.getMaximum()));
		}

		gainControl.setValue(gain);
	}

}
