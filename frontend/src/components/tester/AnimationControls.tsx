import "./AnimationControls.css";
import type { Messages } from "../../i18n/messages";
import type { PetDemoRequest } from "../../pet/petDemo";
import type { PetMood } from "../../pet/petNeeds";
import type { PlaceActivity } from "../../pet/placeWander";
import type { PetReactionKind } from "../../pet/usePet";

type Text = Messages["tester"]["animations"];
type Props = { text: Text; onDemo: (request: PetDemoRequest) => void };

const REACTIONS: PetReactionKind[] = ["feed", "treat", "play", "touch", "pet", "annoyed"];
const MOODS: PetMood[] = ["content", "happy", "hungry", "tired", "bored", "asleep"];
const ACTIVITIES: Exclude<PlaceActivity, "sit">[] = ["walk", "sniff", "forage", "stretch", "raindrop", "butterfly"];

/**
 * Buttons that show any pet animation at once, so testers do not have to wait for it to happen. The garden and forest
 * ones play on the corgi out there, so open that place first.
 */
export function AnimationControls({ text, onDemo }: Props) {
  return (
    <div className="animation-controls">
      <h3 className="animation-controls__title">{text.title}</h3>
      <div className="animation-controls__group">
        {REACTIONS.map((reaction) => (
          <DemoButton key={reaction} label={text.reactions[reaction]} onClick={() => onDemo({ kind: "reaction", reaction })} />
        ))}
      </div>
      <div className="animation-controls__group">
        {MOODS.map((mood) => (
          <DemoButton key={mood} label={text.moods[mood]} onClick={() => onDemo({ kind: "mood", mood })} />
        ))}
        <DemoButton label={text.realMood} onClick={() => onDemo({ kind: "mood", mood: null })} />
      </div>
      <h3 className="animation-controls__title">{text.placesTitle}</h3>
      <div className="animation-controls__group">
        {ACTIVITIES.map((activity) => (
          <DemoButton key={activity} label={text.activities[activity]} onClick={() => onDemo({ kind: "activity", activity })} />
        ))}
      </div>
    </div>
  );
}

function DemoButton({ label, onClick }: { label: string; onClick: () => void }) {
  return (
    <button className="animation-controls__button" type="button" onClick={onClick}>
      {label}
    </button>
  );
}
